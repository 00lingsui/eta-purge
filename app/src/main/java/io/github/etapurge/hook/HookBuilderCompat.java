package io.github.etapurge.hook;

import java.lang.reflect.Method;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;

/**
 * libxposed API 102 / API 100 的统一 Hook 入口。
 *
 * <p>API 102 提供 {@code module.hook(Executable)} 的流式 HookBuilder（setPriority /
 * setExceptionMode / setId / intercept）。API 100 的 hook 接口是
 * {@code hook(Executable, Hooker)} 的老形态，没有 builder、没有 setId、没有
 * ExceptionMode，且 HookHandle 可能直接返回 null；这里按框架实际 API 版本分派，
 * 102 走原路径，100 及以下走反射老接口，保证同一份 dex 在两种框架上都能加载。</p>
 */
public final class HookBuilderCompat {
    private HookBuilderCompat() {}

    /** 目标方法的 Hook 规格；API 100 上 setId/优先级不生效，仅保留拦截语义。 */
    public static final class Spec {
        public final XposedModule module;
        public final Method target;
        public final String id;
        public final XposedInterface.Hooker hooker;

        public Spec(XposedModule module, Method target, String id, XposedInterface.Hooker hooker) {
            this.module = module;
            this.target = target;
            this.id = id;
            this.hooker = hooker;
        }
    }

    /** 框架 API 版本；拿不到时按 102 处理（新版框架默认路径）。 */
    public static int apiVersion(XposedModule module) {
        try {
            return module.getApiVersion();
        } catch (Throwable t) {
            return 102;
        }
    }

    public static boolean isLegacy(XposedModule module) {
        return apiVersion(module) < 101;
    }

    /**
     * 安装一个 Hook。102 上使用 HookBuilder；100 上反射调用老式 hook(Executable, Hooker)。
     */
    public static XposedInterface.HookHandle install(Spec spec) {
        if (!isLegacy(spec.module)) {
            return spec.module.hook(spec.target)
                    .setPriority(XposedInterface.PRIORITY_DEFAULT)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .setId(spec.id)
                    .intercept(spec.hooker);
        }
        return installLegacy(spec);
    }

    private static XposedInterface.HookHandle installLegacy(Spec spec) {
        try {
            java.lang.reflect.Method m = findLegacyHook(spec.module.getClass());
            if (m == null) {
                throw new NoSuchMethodException("hook(Executable, Hooker) 不存在");
            }
            Object out = m.invoke(spec.module, spec.target, spec.hooker);
            if (out instanceof XposedInterface.HookHandle) {
                return (XposedInterface.HookHandle) out;
            }
            // API 100 的 hook(Executable, Hooker) 返回 void：视为安装成功
            return new LegacyHandle(spec.target, spec.id);
        } catch (Throwable t) {
            HookRuntime.log(android.util.Log.WARN,
                    "legacy hook install failed: " + spec.id + " (" + t.getClass().getSimpleName() + ")", t);
            return null;
        }
    }

    /** 老框架 hook 返回 void 时用的占位句柄。 */
    private static final class LegacyHandle implements XposedInterface.HookHandle {
        private final Method executable;
        private final String id;

        LegacyHandle(Method executable, String id) {
            this.executable = executable;
            this.id = id;
        }

        @Override public java.lang.reflect.Executable getExecutable() { return executable; }

        @Override public String getId() { return id; }

        @Override public XposedInterface.HookHandle replaceHook(XposedInterface.Hooker hooker) {
            return this;
        }

        @Override public void unhook() {
        }
    }

    /** 在类及其父类里找 hook(Executable, Hooker)。 */
    private static java.lang.reflect.Method findLegacyHook(Class<?> cls) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals("hook")) continue;
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 2 && java.lang.reflect.Executable.class.isAssignableFrom(p[0])) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }
}
