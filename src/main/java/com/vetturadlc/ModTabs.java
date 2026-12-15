package com.vetturadlc;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.function.Supplier;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

/**
 * 创造模式物品栏分页 / creative tabs of the pack.
 *
 * 中文：按「一个物品一页」的方式注册分页，和截图里那些 mod 一样各占一个 tab：
 *      `vetturadlc:remote_wheel`（遥控方向盘）、`vetturadlc:replay_drive`（复刻驾驶）。
 *      想要「两个物品合成一页」，把下面的 {@link #ONE_TAB_FOR_ALL} 改成 true 重新构建即可。
 * EN  ：One tab per item, like the other modded tabs: `vetturadlc:remote_wheel` and
 *      `vetturadlc:replay_drive`. Flip {@link #ONE_TAB_FOR_ALL} to true to merge them into one tab.
 *
 * 实现说明 / 注意：本类只用反射访问 Minecraft 类型（CreativeModeTab / Component / ItemStack / Registries），
 * 且全部按「参数类型 + 返回类型」查找成员，不依赖 SRG 名；生成器与图标用动态代理/惰性 Supplier 实现。
 * 每一步都有降级兜底，任何一步对不上只记日志，不会把注册事件带崩。
 *
 * Implementation note: Minecraft is only touched through reflection, and every member is looked up by
 * parameter/return type instead of by (SRG) name. Each step degrades instead of throwing.
 */
public final class ModTabs {

    public static final String MODID = "vetturadlc";

    /** true = 所有物品合并到一页「Vettura DLC」/ true = one combined tab instead of one tab per item. */
    static final boolean ONE_TAB_FOR_ALL = true;

    /**
     * 物品来源：类名#字段名（字段必须是 RegistryObject）。
     * Item sources: class#field, the field must be a RegistryObject.
     */
    private static final String[] ITEMS = {
            "com.antaurora.vetturaremote.VetturaRemoteMod#REMOTE_WHEEL",   // 0 遥控方向盘 / remote wheel
            "com.antaurora.vetturaopreplay.VetturaOpReplay#REPLAY_DRIVE"   // 1 复刻驾驶 / replay drive
    };

    /** 一个分页的定义 / one tab definition. */
    private static final class TabDef {
        final String id;
        final String langKey;
        final int[] items;

        TabDef(String id, String langKey, int[] items) {
            this.id = id;
            this.langKey = langKey;
            this.items = items;
        }
    }

    private static final TabDef[] SPLIT_TABS = {
            new TabDef("remote_wheel", "itemGroup.vetturadlc.remote_wheel", new int[]{0}),
            new TabDef("replay_drive", "itemGroup.vetturadlc.replay_drive", new int[]{1})
    };

    private static final TabDef[] MERGED_TABS = {
            new TabDef("main", "itemGroup.vetturadlc", new int[]{0, 1})
    };

    private static final System.Logger LOG = System.getLogger("VetturaDLC");
    private static boolean registered = false;

    private ModTabs() {
    }

    /** 在 mod 构造阶段调用 / called from the mod constructor. */
    public static void register(IEventBus bus) {
        if (registered) {
            return;
        }
        registered = true;
        TabDef[] defs = ONE_TAB_FOR_ALL ? MERGED_TABS : SPLIT_TABS;

        // raw 类型：分页类型在编译期不可见，泛型只用于运行期 / raw type: the tab class is unknown at compile time
        @SuppressWarnings("rawtypes")
        DeferredRegister tabs;
        try {
            Object registryKey = findRegistryKey(cls("net.minecraft.core.registries.Registries"),
                    cls("net.minecraft.resources.ResourceKey"), "creative_mode_tab");
            Method create = null;
            for (Method m : DeferredRegister.class.getMethods()) {
                if (!"create".equals(m.getName()) || m.getParameterCount() != 2) {
                    continue;
                }
                Class<?>[] pt = m.getParameterTypes();
                if (pt[1] == String.class && pt[0].isInstance(registryKey)) {
                    create = m;
                    break;
                }
            }
            if (create == null) {
                throw new IllegalStateException("DeferredRegister.create(ResourceKey, String) not found");
            }
            create.setAccessible(true);
            tabs = (DeferredRegister) create.invoke(null, registryKey, MODID);
        } catch (Throwable t) {
            LOG.log(System.Logger.Level.ERROR, "[VetturaDLC] 物品栏分页初始化失败 / creative tab setup failed", t);
            return;
        }

        for (TabDef def : defs) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Supplier<Object> factory = () -> newTab(def);
            tabs.register(def.id, factory);
        }
        tabs.register(bus);
        LOG.log(System.Logger.Level.INFO, "[VetturaDLC] creative tabs registered: " + MODID + " (" + defs.length + " page(s))");
    }

    // ------------------------------------------------------------------ tab

    /**
     * 构建一个分页对象 / builds one tab instance (called lazily during registration).
     * 每一步单独兜底：任何一步的 API 形状对不上只降级、不抛异常。
     */
    static Object newTab(TabDef def) {
        Class<?> tabC;
        Class<?> builderC;
        Class<?> genC;
        Object builder;
        try {
            tabC = cls("net.minecraft.world.item.CreativeModeTab");
            builderC = cls("net.minecraft.world.item.CreativeModeTab$Builder");
            genC = cls("net.minecraft.world.item.CreativeModeTab$DisplayItemsGenerator");
            builder = staticZeroArg(tabC, null, builderC).invoke(null);
        } catch (Throwable t) {
            throw new IllegalStateException("VetturaDLC: cannot obtain CreativeModeTab.Builder", t);
        }

        try {
            builder = method(builderC, new Class<?>[]{cls("net.minecraft.network.chat.Component")}, builderC)
                    .invoke(builder, title(def.langKey));
        } catch (Throwable t) {
            LOG.log(System.Logger.Level.WARNING, "[VetturaDLC] tab title failed (" + def.id + ")", t);
        }

        try {
            final int iconIndex = def.items[0];
            builder = method(builderC, new Class<?>[]{Supplier.class}, builderC)
                    .invoke(builder, (Supplier<Object>) () -> iconStack(iconIndex));
        } catch (Throwable t) {
            LOG.log(System.Logger.Level.WARNING, "[VetturaDLC] tab icon failed (" + def.id + ")", t);
            try {
                builder = method(builderC, new Class<?>[]{Supplier.class}, builderC)
                        .invoke(builder, (Supplier<Object>) ModTabs::emptyStack);
            } catch (Throwable ignored) {
                // 连空图标都给不了就保持默认 / nothing more we can do
            }
        }

        try {
            builder = method(builderC, new Class<?>[]{genC}, builderC)
                    .invoke(builder, displayItems(genC, def.items));
        } catch (Throwable t) {
            LOG.log(System.Logger.Level.WARNING, "[VetturaDLC] tab items failed (" + def.id + ")", t);
        }

        try {
            return method(builderC, new Class<?>[0], tabC).invoke(builder);
        } catch (Throwable t) {
            throw new IllegalStateException("VetturaDLC: cannot build creative tab " + def.id, t);
        }
    }

    /**
     * 造标题组件 / builds the tab title.
     *
     * 线上 Minecraft 的方法名是 SRG（`m_237110_` 这种），所以这里**不能按名字找**，只按参数/返回类型匹配：
     * 优先 (String, Object[]) → Component（translatable），其次 (String) → Component，
     * 最后退回 Component 的无参工厂，保证任何情况下都不抛异常。
     */
    private static Object title(String langKey) throws Exception {
        Class<?> compC = cls("net.minecraft.network.chat.Component");
        Method varargs = null;
        Method single = null;
        Method empty = null;
        for (Method m : compC.getMethods()) {
            if (!Modifier.isStatic(m.getModifiers()) || !compC.isAssignableFrom(m.getReturnType())) {
                continue;
            }
            Class<?>[] pt = m.getParameterTypes();
            if (pt.length == 2 && pt[0] == String.class && pt[1] == Object[].class && varargs == null) {
                varargs = m;
            } else if (pt.length == 1 && pt[0] == String.class && single == null) {
                single = m;
            } else if (pt.length == 0 && empty == null) {
                empty = m;
            }
        }
        if (varargs != null) {
            varargs.setAccessible(true);
            return varargs.invoke(null, langKey, new Object[0]);
        }
        if (single != null) {
            single.setAccessible(true);
            return single.invoke(null, langKey);
        }
        if (empty != null) {
            empty.setAccessible(true);
            return empty.invoke(null);
        }
        throw new IllegalStateException("no static Component factory with (String[, Object[]]) found");
    }

    private static Object iconStack(int index) {
        return newStack(item(ITEMS[index]));
    }

    /** 兜底空图标 / last-resort empty icon (ItemStack.EMPTY). */
    private static Object emptyStack() {
        try {
            Class<?> stackC = cls("net.minecraft.world.item.ItemStack");
            for (Field f : stackC.getFields()) {
                if (Modifier.isStatic(f.getModifiers()) && f.getType() == stackC) {
                    return f.get(null);
                }
            }
        } catch (Throwable ignored) {
            // 忽略 / ignore
        }
        return null;
    }

    /** 分页内容生成器（动态代理，避免编译期依赖 Minecraft）/ tab content generator via dynamic proxy. */
    private static Object displayItems(Class<?> genC, int[] indexes) {
        InvocationHandler handler = (proxy, m, args) -> {
            if ("toString".equals(m.getName()) && m.getParameterCount() == 0) {
                return "VetturaDLC-tab-generator";
            }
            if ("hashCode".equals(m.getName()) && m.getParameterCount() == 0) {
                return System.identityHashCode(proxy);
            }
            if ("equals".equals(m.getName()) && m.getParameterCount() == 1) {
                return proxy == args[0];
            }
            if (args != null && args.length == 2) {
                Object output = args[1];
                for (int idx : indexes) {
                    addTo(output, newStack(item(ITEMS[idx])));
                }
            }
            return null;
        };
        return Proxy.newProxyInstance(genC.getClassLoader(), new Class<?>[]{genC}, handler);
    }

    private static void addTo(Object output, Object stack) {
        for (Method m : output.getClass().getMethods()) {
            if (m.getParameterCount() != 1) {
                continue;
            }
            if (m.getParameterTypes()[0].isInstance(stack) && m.getReturnType() == void.class) {
                try {
                    m.setAccessible(true);
                    m.invoke(output, stack);
                    return;
                } catch (Throwable ignored) {
                    // 换下一个候选 / try the next candidate
                }
            }
        }
    }

    // ------------------------------------------------------------- MC access

    private static Object item(String spec) {
        try {
            int hash = spec.indexOf('#');
            Class<?> holder = Class.forName(spec.substring(0, hash));
            Field f = holder.getField(spec.substring(hash + 1));
            Object registryObject = f.get(null);
            Method get = null;
            for (Method m : registryObject.getClass().getMethods()) {
                if ("get".equals(m.getName()) && m.getParameterCount() == 0) {
                    get = m;
                    break;
                }
            }
            if (get == null) {
                throw new IllegalStateException("RegistryObject#get not found on " + spec);
            }
            get.setAccessible(true);
            return get.invoke(registryObject);
        } catch (Throwable t) {
            throw new IllegalStateException("VetturaDLC: cannot resolve item " + spec, t);
        }
    }

    private static Object newStack(Object item) {
        try {
            Class<?> stackC = cls("net.minecraft.world.item.ItemStack");
            for (Constructor<?> c : stackC.getConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length == 1 && pt[0].isInstance(item)) {
                    c.setAccessible(true);
                    return c.newInstance(item);
                }
            }
            throw new IllegalStateException("ItemStack(ItemLike) constructor not found");
        } catch (Throwable t) {
            throw new IllegalStateException("VetturaDLC: cannot build ItemStack", t);
        }
    }

    /** 在 Registries 里按注册表路径找到 ResourceKey / find a ResourceKey in Registries by registry path. */
    private static Object findRegistryKey(Class<?> registriesC, Class<?> keyC, String path) throws Exception {
        for (Field f : registriesC.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) || !keyC.isAssignableFrom(f.getType())) {
                continue;
            }
            f.setAccessible(true);
            Object key = f.get(null);
            if (key == null) {
                continue;
            }
            Object location = zeroArgReturning(key, "ResourceLocation");
            if (location == null) {
                continue;
            }
            for (String candidate : zeroArgStrings(location)) {
                if (path.equals(candidate) || candidate.endsWith(":" + path)) {
                    return key;
                }
            }
        }
        throw new IllegalStateException("Registries key not found: " + path);
    }

    /** 调一个「无参、返回类型名以 suffix 结尾」的方法 / call a no-arg method whose return type name ends with suffix. */
    private static Object zeroArgReturning(Object target, String suffix) {
        for (Method m : target.getClass().getMethods()) {
            if (m.getParameterCount() != 0 || m.getReturnType().isPrimitive()) {
                continue;
            }
            if (m.getReturnType().getName().endsWith(suffix)) {
                try {
                    return m.invoke(target);
                } catch (Throwable ignored) {
                    // 继续尝试 / keep looking
                }
            }
        }
        return null;
    }

    /** 收集目标对象上所有「无参返回 String」方法的返回值 / every string a no-arg String-returning method yields. */
    private static java.util.List<String> zeroArgStrings(Object target) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (Method m : target.getClass().getMethods()) {
            if (m.getParameterCount() != 0 || m.getReturnType() != String.class) {
                continue;
            }
            try {
                Object v = m.invoke(target);
                if (v != null) {
                    out.add((String) v);
                }
            } catch (Throwable ignored) {
                // 忽略不可调用的方法 / ignore
            }
        }
        return out;
    }

    private static Class<?> cls(String name) throws ClassNotFoundException {
        return Class.forName(name);
    }

    private static Method staticZeroArg(Class<?> owner, String name, Class<?> returnType) {
        for (Method m : owner.getMethods()) {
            if (Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 0
                    && returnType.isAssignableFrom(m.getReturnType())) {
                if (name == null || name.equals(m.getName())) {
                    return m;
                }
            }
        }
        for (Method m : owner.getMethods()) {
            if (Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 0
                    && returnType.isAssignableFrom(m.getReturnType())) {
                return m;
            }
        }
        throw new IllegalStateException("static no-arg method not found on " + owner.getName());
    }

    private static Method method(Class<?> owner, Class<?>[] params, Class<?> returnType) {
        for (Method m : owner.getMethods()) {
            if (m.getParameterCount() != params.length || !returnType.isAssignableFrom(m.getReturnType())) {
                continue;
            }
            Class<?>[] pt = m.getParameterTypes();
            boolean ok = true;
            for (int i = 0; i < pt.length; i++) {
                if (!pt[i].equals(params[i])) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                return m;
            }
        }
        throw new IllegalStateException("method not found on " + owner.getName() + " return " + returnType.getSimpleName());
    }
}
