import auth from '@/plugins/auth'
import router, { constantRoutes, dynamicRoutes } from '@/router'
import { getRouters } from '@/api/menu'
import Layout from '@/layout/index'
import KbPortalLayout from '@/layout/KbPortalLayout'
import ParentView from '@/components/ParentView'
import InnerLink from '@/layout/components/InnerLink'

const permission = {
  state: {
    routes: [],
    addRoutes: [],
    defaultRoutes: [],
    topbarRouters: [],
    sidebarRouters: []
  },
  mutations: {
    SET_ROUTES: (state, routes) => {
      state.addRoutes = routes
      state.routes = constantRoutes.concat(routes)
    },
    SET_DEFAULT_ROUTES: (state, routes) => {
      state.defaultRoutes = constantRoutes.concat(routes)
    },
    SET_TOPBAR_ROUTES: (state, routes) => {
      state.topbarRouters = routes
    },
    SET_SIDEBAR_ROUTERS: (state, routes) => {
      state.sidebarRouters = routes
    },
  },
  actions: {
    // 生成路由
    GenerateRoutes({ commit }) {
      return new Promise(resolve => {
        // 向后端请求路由数据
        getRouters().then(res => {
          const sdata = JSON.parse(JSON.stringify(res.data))
          const rdata = JSON.parse(JSON.stringify(res.data))
          const sidebarRoutes = filterAsyncRouter(sdata)
          const rewriteRoutes = filterAsyncRouter(rdata, false, true)
          patchKbPortalRoutes(rewriteRoutes)
          const asyncRoutes = filterDynamicRoutes(dynamicRoutes)
          rewriteRoutes.push({ path: '*', redirect: '/404', hidden: true })
          router.addRoutes(asyncRoutes)
          commit('SET_ROUTES', rewriteRoutes)
          commit('SET_SIDEBAR_ROUTERS', constantRoutes.concat(sidebarRoutes))
          commit('SET_DEFAULT_ROUTES', sidebarRoutes)
          commit('SET_TOPBAR_ROUTES', sidebarRoutes)
          resolve(rewriteRoutes)
        })
      })
    }
  }
}

// 遍历后台传来的路由字符串，转换为组件对象
function filterAsyncRouter(asyncRouterMap, lastRouter = false, type = false) {
  return asyncRouterMap.filter(route => {
    if (type && route.children) {
      route.children = filterChildren(route.children)
    }
    if (route.component) {
      // Layout ParentView 组件特殊处理
      if (route.component === 'Layout') {
        route.component = isKbPortalRoute(route) ? KbPortalLayout : Layout
      } else if (route.component === 'KbPortalLayout') {
        route.component = KbPortalLayout
      } else if (route.component === 'ParentView') {
        route.component = ParentView
      } else if (route.component === 'InnerLink') {
        route.component = InnerLink
      } else {
        route.component = loadView(route.component)
      }
    }
    if (route.children != null && route.children && route.children.length) {
      route.children = filterAsyncRouter(route.children, route, type)
    } else {
      delete route['children']
      delete route['redirect']
    }
    return true
  })
}

function filterChildren(childrenMap, lastRouter = false) {
  var children = []
  childrenMap.forEach(el => {
    el.path = lastRouter ? lastRouter.path + '/' + el.path : el.path
    if (el.children && el.children.length && el.component === 'ParentView') {
      children = children.concat(filterChildren(el.children, el))
    } else {
      children.push(el)
    }
  })
  return children
}

function isKbPortalRoute(route) {
  const path = route.path || ''
  return path === '/kb' || path.startsWith('/kb/')
}

function pickDefaultChild(prefix, paths) {
  const exact = paths.filter(p => p.startsWith(prefix + '/'))
  if (!exact.length) {
    return null
  }
  for (const name of ['index', 'user', 'operlog']) {
    const candidate = prefix + '/' + name
    if (exact.includes(candidate)) {
      return candidate
    }
  }
  return exact.sort()[0]
}

function addMissingParentRedirects(route) {
  if (!route.children || !route.children.length) {
    return
  }
  const paths = route.children
    .filter(child => child.path && !child.redirect)
    .map(child => child.path)
  const prefixes = new Set()
  paths.forEach(path => {
    const parts = path.split('/')
    for (let i = 1; i < parts.length; i++) {
      prefixes.add(parts.slice(0, i).join('/'))
    }
  })
  const redirects = []
  prefixes.forEach(prefix => {
    if (paths.includes(prefix) || route.children.some(child => child.path === prefix)) {
      return
    }
    const target = pickDefaultChild(prefix, paths)
    if (!target) {
      return
    }
    redirects.push({
      path: prefix,
      redirect: `${route.path}/${target}`.replace(/\/+/g, '/'),
      hidden: true
    })
  })
  if (redirects.length) {
    route.children = redirects.concat(route.children)
  }
}

function patchKbPortalRoutes(routes) {
  routes.forEach(route => {
    if (route.path === '/kb') {
      route.redirect = '/kb/home'
      route.alwaysShow = true
      route.hidden = true
    }
    if (route.children && route.children.length) {
      addMissingParentRedirects(route)
      patchKbPortalRoutes(route.children)
    }
  })
}

// 动态路由遍历，验证是否具备权限
export function filterDynamicRoutes(routes) {
  const res = []
  routes.forEach(route => {
    if (route.permissions) {
      if (auth.hasPermiOr(route.permissions)) {
        res.push(route)
      }
    } else if (route.roles) {
      if (auth.hasRoleOr(route.roles)) {
        res.push(route)
      }
    }
  })
  return res
}

export const loadView = (view) => {
  if (process.env.NODE_ENV === 'development') {
    return (resolve) => require([`@/views/${view}`], resolve)
  } else {
    // 使用 import 实现生产环境的路由懒加载
    return () => import(`@/views/${view}`)
  }
}

export default permission
