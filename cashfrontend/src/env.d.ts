/// <reference types="vite/client" />

interface ImportMetaEnv {
    readonly VITE_APP_BASE_API: string; // API 基础路径
    readonly VITE_APP_CONTEXT_PATH: string; // 路由上下文路径
    readonly VITE_APP_TITLE: string; // 应用标题
    readonly VITE_APP_ENV: string; // 环境变量
    // 其他环境变量声明...
}

interface ImportMeta {
    readonly env: ImportMetaEnv;
}
