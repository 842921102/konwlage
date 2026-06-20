#!/usr/bin/env bash
# 预热本机 Ollama Embedding，避免 AI 问答首次检索冷启动慢（3~10 秒）
set -euo pipefail

OLLAMA_URL="${OLLAMA_URL:-http://127.0.0.1:11434}"
MODEL="${EMBED_MODEL:-bge-m3}"

if ! curl -sf "${OLLAMA_URL}/api/tags" >/dev/null; then
  echo "Ollama 未运行，请先启动 Ollama 应用"
  exit 1
fi

echo "预热 Embedding 模型: ${MODEL}"
curl -sf "${OLLAMA_URL}/api/embeddings" \
  -H 'Content-Type: application/json' \
  -d "{\"model\":\"${MODEL}\",\"prompt\":\"warmup\"}" >/dev/null

echo "完成。模型将保持加载（建议设置 OLLAMA_KEEP_ALIVE=30m）"
