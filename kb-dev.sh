#!/bin/bash
# 企业知识库本地开发一键脚本
# 用法: ./kb-dev.sh {start|stop|restart|status|logs|watch}
#
# 示例:
#   ./kb-dev.sh start          启动前后端
#   ./kb-dev.sh watch          守护模式（后端挂了自动重启，推荐）
#   ./kb-dev.sh start --build  先打包后端再启动
#   ./kb-dev.sh restart        重启
#   ./kb-dev.sh status         查看状态
#   ./kb-dev.sh logs           查看最近日志

set -e

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
BACKEND_DIR="$ROOT_DIR/ruoyi-admin"
FRONTEND_DIR="$ROOT_DIR/ruoyi-ui"
BACKEND_JAR="$BACKEND_DIR/target/ruoyi-admin.jar"
LOG_DIR="$ROOT_DIR/logs"
BACKEND_LOG="$LOG_DIR/kb-backend.log"
FRONTEND_LOG="$LOG_DIR/kb-frontend.log"
BACKEND_PORT=8110
FRONTEND_PORT="${KB_FRONTEND_PORT:-1024}"
BACKEND_PID_FILE="$LOG_DIR/kb-backend.pid"
# 8GB 机器 + Dify Docker 约占 2.5GB，Java 堆上限不宜过大，否则会被系统 SIGKILL(137)
JVM_OPTS="${KB_JVM_OPTS:--Duser.timezone=Asia/Shanghai -Xms256m -Xmx768m -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=$LOG_DIR/heapdump.hprof}"

mkdir -p "$LOG_DIR"

backend_pids() {
  # 兼容绝对路径与 `java -jar target/ruoyi-admin.jar` 等手动启动方式
  pgrep -f 'ruoyi-admin\.jar' 2>/dev/null || true
}

port_pids() {
  lsof -ti ":$BACKEND_PORT" 2>/dev/null || true
}

ensure_port_free() {
  local pids
  pids="$(port_pids)"
  if [ -n "$pids" ]; then
    echo ">> 释放端口 $BACKEND_PORT (pid: $(echo "$pids" | tr '\n' ' '))"
    echo "$pids" | xargs kill -TERM 2>/dev/null || true
    sleep 2
    pids="$(port_pids)"
    if [ -n "$pids" ]; then
      echo "$pids" | xargs kill -9 2>/dev/null || true
    fi
  fi
}

frontend_pids() {
  pgrep -f "vue-cli-service serve" 2>/dev/null || true
}

http_ready() {
  local url="$1"
  curl -s -o /dev/null -w "%{http_code}" --max-time 3 "$url" 2>/dev/null | grep -qE '200|404'
}

backend_alive() {
  [ -n "$(backend_pids)" ] && http_ready "http://localhost:$BACKEND_PORT/"
}

wait_http() {
  local url="$1"
  local max="${2:-30}"
  local i=1
  while [ "$i" -le "$max" ]; do
    if http_ready "$url"; then
      return 0
    fi
    sleep 1
    i=$((i + 1))
  done
  return 1
}

build_backend() {
  echo ">> 正在打包后端..."
  (cd "$ROOT_DIR" && mvn -pl ruoyi-admin -am package -DskipTests -q)
  if [ ! -f "$BACKEND_JAR" ]; then
    echo "错误: 未找到 $BACKEND_JAR"
    exit 1
  fi
  echo ">> 后端打包完成"
}

start_backend() {
  local pids
  pids="$(backend_pids)"
  if [ -n "$pids" ]; then
    if http_ready "http://localhost:$BACKEND_PORT/"; then
      echo "后端已在运行 (pid: $(echo "$pids" | tr '\n' ' '))"
      return 0
    fi
    echo ">> 检测到僵死后端进程，正在清理..."
    echo "$pids" | xargs kill -TERM 2>/dev/null || true
    sleep 2
    pids="$(backend_pids)"
    if [ -n "$pids" ]; then
      echo "$pids" | xargs kill -9 2>/dev/null || true
    fi
    ensure_port_free
  fi
  if [ ! -f "$BACKEND_JAR" ]; then
    build_backend
  fi
  echo ">> 启动后端 http://localhost:$BACKEND_PORT (堆内存上限 768MB，可通过 KB_JVM_OPTS 覆盖)"
  nohup java $JVM_OPTS -jar "$BACKEND_JAR" --spring.profiles.active=druid >> "$BACKEND_LOG" 2>&1 &
  echo $! > "$BACKEND_PID_FILE"
  if wait_http "http://localhost:$BACKEND_PORT/"; then
    echo ">> 后端启动成功"
  else
    echo "错误: 后端启动超时，请查看 $BACKEND_LOG"
    exit 1
  fi
}

start_frontend() {
  local pids
  pids="$(frontend_pids)"
  if [ -n "$pids" ]; then
    echo "前端已在运行 (pid: $(echo "$pids" | tr '\n' ' '))"
    return 0
  fi
  if [ ! -d "$FRONTEND_DIR/node_modules" ]; then
    echo ">> 首次运行，正在安装前端依赖..."
    (cd "$FRONTEND_DIR" && npm install)
  fi
  echo ">> 启动前端 http://localhost:$FRONTEND_PORT"
  (
    cd "$FRONTEND_DIR"
    export port="$FRONTEND_PORT"
    nohup npm run dev >> "$FRONTEND_LOG" 2>&1 &
  )
  if wait_http "http://localhost:$FRONTEND_PORT/" 45; then
    echo ">> 前端启动成功"
  else
    echo "警告: 前端仍在编译，请稍后访问或查看 $FRONTEND_LOG"
  fi
}

stop_backend() {
  local pids
  pids="$(backend_pids)"
  if [ -z "$pids" ]; then
    pids="$(port_pids)"
    if [ -z "$pids" ]; then
      echo "后端未运行"
      return 0
    fi
  fi
  echo ">> 停止后端..."
  echo "$pids" | xargs kill -TERM 2>/dev/null || true
  sleep 2
  pids="$(backend_pids)"
  if [ -n "$pids" ]; then
    echo "$pids" | xargs kill -9 2>/dev/null || true
  fi
  ensure_port_free
  echo ">> 后端已停止"
}

stop_frontend() {
  local pids
  pids="$(frontend_pids)"
  if [ -z "$pids" ]; then
    echo "前端未运行"
    return 0
  fi
  echo ">> 停止前端..."
  echo "$pids" | xargs kill -TERM 2>/dev/null || true
  sleep 2
  pids="$(frontend_pids)"
  if [ -n "$pids" ]; then
    echo "$pids" | xargs kill -9 2>/dev/null || true
  fi
  echo ">> 前端已停止"
}

print_status() {
  echo "----------------------------------------"
  echo "企业知识库开发环境"
  echo "----------------------------------------"
  if http_ready "http://localhost:$BACKEND_PORT/"; then
    echo "后端: 运行中  http://localhost:$BACKEND_PORT"
  elif [ -n "$(port_pids)" ]; then
    echo "后端: 僵死(占端口无响应)  http://localhost:$BACKEND_PORT  → 请执行 ./kb-dev.sh restart"
  else
    echo "后端: 未运行  http://localhost:$BACKEND_PORT"
  fi
  if http_ready "http://localhost:$FRONTEND_PORT/"; then
    echo "前端: 运行中  http://localhost:$FRONTEND_PORT"
  else
    echo "前端: 未运行  http://localhost:$FRONTEND_PORT"
  fi
  echo "日志: $BACKEND_LOG"
  echo "      $FRONTEND_LOG"
  echo "----------------------------------------"
}

show_logs() {
  echo "=== 后端日志 (最近 30 行) ==="
  tail -n 30 "$BACKEND_LOG" 2>/dev/null || echo "(无日志)"
  echo ""
  echo "=== 前端日志 (最近 30 行) ==="
  tail -n 30 "$FRONTEND_LOG" 2>/dev/null || echo "(无日志)"
}

watch_backend() {
  echo "========================================"
  echo "  后端守护模式（异常退出自动重启）"
  echo "  按 Ctrl+C 停止"
  echo "========================================"
  if [ ! -f "$BACKEND_JAR" ]; then
    build_backend
  fi
  start_frontend
  while true; do
    if ! backend_alive; then
      echo "[$(date '+%Y-%m-%d %H:%M:%S')] 后端已退出，10 秒后自动重启..."
      stop_backend 2>/dev/null || true
      sleep 2
      if start_backend; then
        echo "[$(date '+%Y-%m-%d %H:%M:%S')] 后端重启成功"
      else
        echo "[$(date '+%Y-%m-%d %H:%M:%S')] 重启失败，30 秒后再试"
        sleep 30
      fi
    else
      sleep 15
    fi
  done
}

usage() {
  echo "用法: $0 {start|stop|restart|status|logs|watch} [--build]"
  echo ""
  echo "  start [--build]   启动前后端（--build 会先打包后端）"
  echo "  watch             守护模式：后端挂了自动重启（开发推荐）"
  echo "  stop              停止前后端"
  echo "  restart [--build] 重启"
  echo "  status            查看运行状态"
  echo "  logs              查看最近日志"
  echo ""
  echo "环境变量:"
  echo "  KB_FRONTEND_PORT  前端端口，默认 1024"
  echo "  KB_JVM_OPTS       JVM 参数，默认 -Xmx768m"
}

ACTION="${1:-}"
BUILD_FLAG="${2:-}"

if [ -z "$ACTION" ]; then
  usage
  exit 1
fi

case "$ACTION" in
  start)
    if [ "$BUILD_FLAG" = "--build" ]; then
      build_backend
    fi
    start_backend
    start_frontend
    echo ""
    print_status
    echo "访问: http://localhost:$FRONTEND_PORT"
    ;;
  stop)
    stop_frontend
    stop_backend
    ;;
  restart)
    stop_frontend
    stop_backend
    sleep 1
    if [ "$BUILD_FLAG" = "--build" ]; then
      build_backend
    fi
    start_backend
    start_frontend
    echo ""
    print_status
    ;;
  status)
    print_status
    ;;
  logs)
    show_logs
    ;;
  watch)
    watch_backend
    ;;
  *)
    usage
    exit 1
    ;;
esac
