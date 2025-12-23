import request from '@/utils/Request'
import {handleTree} from '@/utils/Jinbooks'
import useUserStore from '@/store/modules/user'
import i18n from '@/languages'

const {t} = i18n.global;

const mapMenu: any = {}
const mapParentIds: any = {}
const mapChildren: any = {}
const additionalMenu: any = {}

function setChildrenMenu(menus: any): any {
    menus.forEach((t: any) => {
        if (t.meta.activeMenu && !t.meta.activeMenu.startsWith('/')) {
            t.meta.activeMenu = '/' + t.meta.activeMenu
        }
        if (t.children && t.children.length > 0) {
            setChildrenMenu(t.children)
        }
    })
}

/**
 * 转换成router可用的格式
 * @param menu
 */
function formatMenu(menu: any): any {
    const icon: any = (menu.resStyle || "list").replace("anticon-", '')
    let requestUrl: any = menu.requestUrl;
    // 斜杠开头去掉
    if (requestUrl && menu.requestUrl.startsWith('/')) {
        requestUrl = menu.requestUrl.substring(1);
    }

    return {
        "id": menu.id,
        "parentId": menu.parentId,
        "name": menu.permission,
        "path": menu.requestUrl || menu.permission,
        "query": menu.params || null,
        "hidden": menu.isVisible !== 'y',
        "redirect": "noRedirect",
        "component": mapParentIds[menu.id] && mapChildren[menu.id].filter((t: any) => t.isVisible === 'y').length > 0
            ? "ParentView"
            : requestUrl,
        "alwaysShow": !!mapParentIds[menu.id] && mapChildren[menu.id].filter((t: any) => t.isVisible === 'y').length > 0,
        "permissions": [menu.permission],
        "meta": {
            "title": menu.i18n && t(menu.i18n).indexOf('.') < 0
                ? t(menu.i18n)
                : menu.resName,
            "icon": icon,
            "noCache": menu.isCache === 'n',
            "link": menu.isFrame === 'y' ? menu.requestUrl : null,
            "activeMenu": mapMenu[menu.parentId]
                ? (mapMenu[menu.parentId].requestUrl || mapMenu[menu.parentId].permission)
                : null
        },
        "raw": menu
    }
}

// 获取路由
export const getRouters: any = () => {
    return new Promise((resolve: any, reject: any) => {
        request({
            url: '/open/func/list?_allow_anonymous=true&appId=1',
            method: 'get'
        }).then((res: any) => {
            useUserStore().permissions = res.data.functions.map((t: any) => {
                return t.permission
            })
            const functions: any = res.data.functions.filter((t: any) => t.status === "1" && t.classify === 'MENU')
                .sort((a: any, b: any) => a.sortIndex - b.sortIndex)
            const menus: any = functions.filter((t: any) => t.status === "1" && t.classify === 'MENU')
            menus.forEach((item: any) => {
                mapMenu[item.id] = item
                mapParentIds[item.parentId] = item
                if (!mapChildren[item.parentId]) {
                    mapChildren[item.parentId] = []
                }
                mapChildren[item.parentId].push(item)
            })
            // 预处理空菜单,过滤出不需要显示在菜单中，但需要定义路由的菜单（附件的隐藏菜单）
            for (let key in mapChildren) {
                const children: any = mapChildren[key]
                children.filter((t: any) => t.isVisible !== 'y').forEach((t: any) => {
                    additionalMenu[t.id] = formatMenu(t)
                })
            }

            let tree: any = menus
                // 此处同时需要过滤additionalMenu中的隐藏菜单，后续单独处理
                .filter((t: any) => {
                    return t.status === "1" && t.classify === 'MENU'
                        && !additionalMenu[t.id]
                        && !(t.requestUrl && t.requestUrl.startsWith('/redirect'))
                })
                .map((menu: any) => {
                    return formatMenu(menu)
                })

            tree = handleTree(tree || [])
            // fallback: ensure purchase/sales menus exist when backend未配置
            const ensureMenu = (rootPath: string): any => {
                return tree.some((r: any) => r.path === rootPath || r.path === ('/' + rootPath))
            }
            const extraMenus: any = []
            if (!ensureMenu('/purchase')) {
                extraMenus.push({
                    path: '/purchase',
                    component: 'Layout',
                    alwaysShow: true,
                    meta: { title: '采购管理', icon: 'shopping' },
                    children: [
                        {
                            path: 'supplier',
                            component: 'purchase/supplier/index',
                            name: 'PurchaseSupplier',
                            meta: { title: '供应商', icon: 'user' }
                        },
                        {
                            path: 'order',
                            component: 'purchase/order/index',
                            name: 'PurchaseOrder',
                            meta: { title: '采购订单', icon: 'list' }
                        }
                    ]
                })
            }
            if (!ensureMenu('/sales')) {
                extraMenus.push({
                    path: '/sales',
                    component: 'Layout',
                    alwaysShow: true,
                    meta: { title: '销售管理', icon: 'sell' },
                    children: [
                        {
                            path: 'customer',
                            component: 'sales/customer/index',
                            name: 'SalesCustomer',
                            meta: { title: '客户', icon: 'user' }
                        },
                        {
                            path: 'invoice',
                            component: 'sales/invoice/index',
                            name: 'SalesInvoice',
                            meta: { title: '发票', icon: 'ticket' }
                        }
                    ]
                })
            }
            tree = tree.concat(extraMenus)
            for (let key in additionalMenu) {
                tree.push(additionalMenu[key])
            }
            const hideTitles = ['账套管理', '配置管理', '准则管理','日志审计']
            const salaryKeepTitles = ['部门', '员工管理', '当月工资计算']
            const markHidden = (nodes: any[]) => {
                nodes.forEach((node: any) => {
                    if (node.meta && hideTitles.includes(node.meta.title)) {
                        node.hidden = true
                    }
                    // hide salary module from sidebar
                    if (node.meta && node.meta.title && node.meta.title.includes('薪资')) {
                        node.hidden = true
                    }
                    
                    if (node.meta && node.meta.title && node.path && node.path.startsWith('/hr')) {
                        if (!salaryKeepTitles.includes(node.meta.title)) {
                            node.hidden = true
                        }
                    }
                    if (node.meta && ['凭证汇总表','明细账'].includes(node.meta.title)) {
                        node.hidden = true
                    }
                    if (node.meta && ['账户汇总'].includes(node.meta.title)) {
                        node.hidden = true
                    }
                    if (node.children && node.children.length) {
                        markHidden(node.children)
                    }
                })
            }
            tree = tree.map((t: any) => {
                if (t.path && !t.path.startsWith('/')) {
                    t.path = '/' + t.path
                }
                if (t.meta.activeMenu && !t.meta.activeMenu.startsWith('/')) {
                    t.meta.activeMenu = '/' + t.meta.activeMenu
                }
                if (!t.children || t.children.length < 1) {
                    const r: any = JSON.parse(JSON.stringify(t))
                    r.children = [t]
                    r.component = 'Layout'
                    r.path = ''
                    r.name = null
                    r.permissions = null
                    markHidden([r])
                    return r
                } else {
                    t.component = 'Layout'
                    setChildrenMenu(t.children)
                    markHidden([t])
                    return t
                }
            })

            // 将首页重定向到第一个页面
            if (tree.length > 0) {
                const index: any = tree[0].children[0]
                tree[0].redirect = index.path
            }
            console.log(tree)
            resolve({
                code: 200,
                data: tree
            })
        }).catch((err: any) => {
            reject(err)
        })
    })
}
