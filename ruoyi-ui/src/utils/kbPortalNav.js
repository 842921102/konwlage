function normalizePath(path) {
  if (!path) return ''
  return path.replace(/\/+/g, '/').replace(/\/$/, '') || '/'
}

function joinPath(base, segment) {
  if (!segment) return normalizePath(base)
  if (segment.startsWith('/')) return normalizePath(segment)
  return normalizePath(`${base}/${segment}`)
}

const KB_TOP_SECTIONS = [
  { key: 'home', title: '首页' },
  { key: 'chat', title: 'AI 问答' },
  { key: 'knowledge', title: '知识库' },
  { key: 'feedback', title: '问题反馈' },
  { key: 'analysis', title: '数据分析' },
  { key: 'more', title: '更多' }
]

function isPageComponent(component) {
  return typeof component === 'function'
}

function pickEntryChild(children) {
  if (!children || !children.length) return null
  const candidates = children.filter(item => item.meta && item.meta.title)
  if (!candidates.length) return null
  return candidates.find(item => {
    const path = item.path || ''
    return path === 'index' || path.endsWith('/index')
  }) || candidates[0]
}

export function findRouteByPath(routes, targetPath, base = '') {
  const goal = normalizePath(targetPath)
  if (!routes || !routes.length) return null
  for (const route of routes) {
    const fullPath = joinPath(base, route.path)
    if (normalizePath(fullPath) === goal) {
      return route
    }
    if (route.children && route.children.length) {
      const found = findRouteByPath(route.children, goal, fullPath)
      if (found) return found
    }
  }
  return null
}

export function collectAccessiblePaths(routes, base = '') {
  const paths = []
  if (!routes || !routes.length) return paths
  routes.forEach(route => {
    const fullPath = joinPath(base, route.path)
    const hasChildren = route.children && route.children.length > 0
    // hidden 只表示不在 RuoYi 侧边栏展示，KB 门户仍应可访问
    if (route.hidden && !hasChildren && !route.meta) {
      return
    }
    if (isPageComponent(route.component) && route.meta && route.meta.title) {
      paths.push(fullPath)
    }
    if (hasChildren) {
      paths.push(...collectAccessiblePaths(route.children, fullPath))
    }
  })
  return paths
}

export function resolveRouteEntryPath(route, base = '') {
  const fullPath = joinPath(base, route.path)
  if (route.redirect && route.redirect !== 'noRedirect') {
    return route.redirect.startsWith('/') ? normalizePath(route.redirect) : joinPath(fullPath, route.redirect)
  }
  const child = pickEntryChild(route.children)
  if (child) {
    return resolveRouteEntryPath(child, fullPath)
  }
  return fullPath
}

function buildTopNavFromFlatChildren(children) {
  const grouped = {}
  children.forEach(route => {
    if (!route.meta || !route.meta.title) return
    const path = normalizePath(route.path)
    const sectionKey = path.split('/')[2]
    if (!sectionKey) return
    if (!grouped[sectionKey]) {
      grouped[sectionKey] = []
    }
    grouped[sectionKey].push(route)
  })

  return KB_TOP_SECTIONS.map(section => {
    const routes = grouped[section.key]
    if (!routes || !routes.length) return null
    const direct = routes.find(route => normalizePath(route.path) === `/kb/${section.key}`)
    const indexRoute = routes.find(route => normalizePath(route.path).endsWith('/index'))
    const entryRoute = direct || indexRoute || routes[0]
    const path = resolveRouteEntryPath(entryRoute, '/kb')
    return {
      title: direct ? direct.meta.title : (section.title || entryRoute.meta.title),
      path,
      prefix: `/kb/${section.key}`
    }
  }).filter(Boolean)
}

function buildTopNavFromNestedChildren(children) {
  return children
    .filter(route => route.meta && route.meta.title)
    .map(route => {
      const path = resolveRouteEntryPath(route, '/kb')
      const navPrefix = normalizePath(path.split('/').slice(0, 3).join('/') || path)
      return {
        title: route.meta.title,
        path,
        prefix: navPrefix === '/kb' ? path : navPrefix
      }
    })
}

export function getKbTopNavItems(menuRouters, permissionRoutes) {
  const sources = [menuRouters, permissionRoutes].filter(Boolean)
  let kbRoute = null
  for (const routes of sources) {
    kbRoute = findRouteByPath(routes, '/kb')
    if (kbRoute && kbRoute.children && kbRoute.children.length) {
      break
    }
  }
  if (!kbRoute || !kbRoute.children || !kbRoute.children.length) {
    return []
  }

  const nestedTopNav = kbRoute.children.some(route => route.children && route.children.length)
  if (nestedTopNav) {
    return buildTopNavFromNestedChildren(kbRoute.children)
  }
  return buildTopNavFromFlatChildren(kbRoute.children)
}

export function filterItemsByAccessibleRoutes(items, menuRouters, prefix = '/kb/more', permissionRoutes) {
  const accessible = new Set(
    collectAccessiblePaths(permissionRoutes || menuRouters).filter(path => path.startsWith(prefix))
  )
  return (items || []).filter(item => accessible.has(normalizePath(item.path)))
}

export function isKbNavActive(route, item) {
  const current = normalizePath(route.path)
  const prefix = normalizePath(item.prefix || item.path)
  if (prefix === '/kb/home') {
    return current === '/kb/home' || current.startsWith('/kb/home/')
  }
  return current === normalizePath(item.path) || current.startsWith(`${prefix}/`) || current === prefix
}
