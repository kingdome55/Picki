package com.sidutech.express.design;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

/**
 * 设计系统 Token 一致性测试（纯 JVM，无需设备）。
 *
 * 校验目标：
 *  1. 语义层 token 齐全，且引用链完整（不悬挂）
 *  2. 品牌色对比度达标（金底不能用白字）
 *  3. 间距/圆角取值受控
 *  4. 新组件布局不含硬编码颜色、字号、间距
 *  5. 新组件 id 统一 app_ 前缀
 *  6. 深色只覆盖语义层，不改基础层
 */
public class DesignTokenTest {

    private static File resDir;
    private static File nightDir;

    private static final Map<String, String> colors = new LinkedHashMap<>();
    private static final Map<String, String> nightColors = new LinkedHashMap<>();
    private static final Map<String, String> dimens = new LinkedHashMap<>();

    private static final Set<String> REQUIRED_SEMANTIC_COLORS = new HashSet<>(Arrays.asList(
            "color_brand", "color_brand_strong", "color_brand_tint", "color_on_brand",
            "color_bg", "color_surface", "color_surface_alt", "color_divider", "color_stroke",
            "color_text_primary", "color_text_secondary", "color_text_tertiary",
            "color_success", "color_warning", "color_danger",
            "color_scrim", "color_skeleton"
    ));

    private static final Set<Integer> ALLOWED_RADII = new HashSet<>(Arrays.asList(6, 14, 16, 99));
    private static final Pattern HEX = Pattern.compile("#[0-9a-fA-F]{6,8}");
    private static final Pattern SP_LITERAL = Pattern.compile("\"\\d+(\\.\\d+)?sp\"");
    private static final Pattern DP_LITERAL = Pattern.compile("\"(\\d+(\\.\\d+)?)dp\"");
    private static final Pattern SPACING_ATTR = Pattern.compile(
            "android:(layout_margin\\w*|padding\\w*)=\"([^\"]+)\"");

    @BeforeClass
    public static void load() throws Exception {
        resDir = locate("src/main/res");
        nightDir = new File(resDir, "values-night");
        parseColors(new File(resDir, "values/tokens_colors.xml"), colors);
        parseColors(new File(nightDir, "tokens_colors.xml"), nightColors);
        parseDimens(new File(resDir, "values/tokens_dimens.xml"), dimens);
    }

    /** 兼容不同工作目录（Gradle 单测 cwd 通常是模块目录）。 */
    private static File locate(String rel) {
        String[] roots = {".", "app", "..", "../app"};
        for (String r : roots) {
            File f = new File(r, rel);
            if (f.isDirectory()) {
                return f;
            }
        }
        throw new IllegalStateException("找不到资源目录: " + rel + "，cwd=" + new File(".").getAbsolutePath());
    }

    // ================= 解析 =================

    private static void parseColors(File file, Map<String, String> out) throws Exception {
        if (!file.exists()) {
            return;
        }
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
        NodeList list = doc.getElementsByTagName("color");
        for (int i = 0; i < list.getLength(); i++) {
            Element el = (Element) list.item(i);
            out.put(el.getAttribute("name"), el.getTextContent().trim());
        }
    }

    private static void parseDimens(File file, Map<String, String> out) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
        NodeList list = doc.getElementsByTagName("dimen");
        for (int i = 0; i < list.getLength(); i++) {
            Element el = (Element) list.item(i);
            out.put(el.getAttribute("name"), el.getTextContent().trim());
        }
    }

    private static List<File> componentLayouts() {
        List<File> out = new ArrayList<>();
        File dir = new File(resDir, "layout");
        File[] files = dir.listFiles((d, name) -> name.startsWith("comp_") && name.endsWith(".xml"));
        if (files != null) {
            out.addAll(Arrays.asList(files));
        }
        return out;
    }

    private static String read(File f) throws Exception {
        return new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
    }

    // ================= 1. token 完整性 =================

    @Test
    public void semanticColors_areCompleteAndResolvable() {
        for (String name : REQUIRED_SEMANTIC_COLORS) {
            assertTrue("缺少语义色 token: " + name, colors.containsKey(name));
            String value = colors.get(name);
            if (value.startsWith("@color/")) {
                String ref = value.substring("@color/".length());
                assertTrue("语义色 " + name + " 指向未定义的基础色 " + ref, colors.containsKey(ref));
            } else {
                assertTrue("语义色 " + name + " 的值非法: " + value, HEX.matcher(value).matches());
            }
        }
    }

    @Test
    public void darkMode_onlyOverridesSemanticLayer() {
        assertFalse("values-night 应覆盖语义层", nightColors.isEmpty());
        for (String name : nightColors.keySet()) {
            assertTrue("深色不应覆盖基础层 token: " + name,
                    name.startsWith("color_"));
        }
        // 深色必须覆盖的核心语义色
        for (String required : new String[]{"color_bg", "color_surface", "color_text_primary"}) {
            assertTrue("深色缺少覆盖: " + required, nightColors.containsKey(required));
        }
    }

    // ================= 2. 对比度 =================

    @Test
    public void brandForeground_meetsContrast() {
        double ratio = contrast(resolve("color_on_brand", colors), resolve("color_brand", colors));
        assertTrue("金底文字对比度不足: " + String.format("%.2f", ratio) + ":1（要求 ≥ 4.5）",
                ratio >= 4.5);
    }

    @Test
    public void primaryTextOnBackground_meetsContrast() {
        double ratio = contrast(resolve("color_text_primary", colors), resolve("color_bg", colors));
        assertTrue("主文字与页面底对比度不足: " + String.format("%.2f", ratio), ratio >= 4.5);
    }

    @Test
    public void secondaryTextOnSurface_meetsContrast() {
        double ratio = contrast(resolve("color_text_secondary", colors), resolve("color_surface", colors));
        assertTrue("次文字与卡片面对比度不足: " + String.format("%.2f", ratio), ratio >= 4.5);
    }

    // ================= 3. 尺寸受控 =================

    @Test
    public void spacingTokens_areMultiplesOf4() {
        for (Map.Entry<String, String> e : dimens.entrySet()) {
            String name = e.getKey();
            if (!name.startsWith("space_")) {
                continue;
            }
            int dp = Integer.parseInt(e.getValue().replace("dp", ""));
            assertEquals("间距 token " + name + " 必须是 4 的倍数（0 允许）",
                    0, dp % 4);
        }
    }

    @Test
    public void radiusTokens_areControlled() {
        for (Map.Entry<String, String> e : dimens.entrySet()) {
            String name = e.getKey();
            if (!name.startsWith("radius_")) {
                continue;
            }
            if (name.equals("radius_pill")) {
                assertTrue("radius_pill 应为 99dp", e.getValue().startsWith("99"));
                continue;
            }
            int dp = Integer.parseInt(e.getValue().replace("dp", ""));
            assertTrue("圆角 token " + name + "=" + dp + "dp 不在允许集合 " + ALLOWED_RADII,
                    ALLOWED_RADII.contains(dp));
        }
    }

    @Test
    public void fontSizeTokens_areSevenLevels() {
        int count = 0;
        for (String name : dimens.keySet()) {
            if (name.startsWith("text_")) {
                count++;
            }
        }
        assertTrue("字号 token 数量异常: " + count, count >= 6 && count <= 8);
    }

    // ================= 4. 组件布局无硬编码 =================

    @Test
    public void componentLayouts_haveNoHardcodedColors() throws Exception {
        List<File> layouts = componentLayouts();
        assertFalse("未找到任何 comp_ 组件布局", layouts.isEmpty());
        for (File f : layouts) {
            String xml = read(f);
            Matcher m = HEX.matcher(xml);
            assertFalse("组件布局出现硬编码颜色: " + f.getName() + " → " + (m.find() ? m.group() : ""),
                    m.reset().find());
        }
    }

    @Test
    public void componentLayouts_haveNoLiteralSp() throws Exception {
        for (File f : componentLayouts()) {
            String xml = read(f);
            assertFalse("组件布局出现字面量字号: " + f.getName(),
                    SP_LITERAL.matcher(xml).find());
        }
    }

    @Test
    public void componentLayouts_spacingOnlyFromTokens() throws Exception {
        for (File f : componentLayouts()) {
            String xml = read(f);
            Matcher m = SPACING_ATTR.matcher(xml);
            while (m.find()) {
                String value = m.group(2);
                if (value.startsWith("@dimen/") || value.equals("0dp")
                        || value.equals("@null") || value.startsWith("?")) {
                    continue;
                }
                // 允许 wrap_content 之外的字面量 dp 仅限 0
                Matcher dp = DP_LITERAL.matcher("\"" + value + "\"");
                if (dp.matches() && "0".equals(dp.group(1))) {
                    continue;
                }
                throw new AssertionError("组件 " + f.getName() + " 的 " + m.group(1)
                        + " 使用了非 token 值: " + value);
            }
        }
    }

    @Test
    public void componentIds_useAppPrefix() throws Exception {
        Pattern idPattern = Pattern.compile("android:id=\"@\\+id/([A-Za-z0-9_]+)\"");
        for (File f : componentLayouts()) {
            Matcher m = idPattern.matcher(read(f));
            while (m.find()) {
                String id = m.group(1);
                assertTrue("组件 id 未使用 app_ 前缀: " + f.getName() + " → " + id,
                        id.startsWith("app_"));
            }
        }
    }

    // ================= 5. 主题可用性 =================

    @Test
    public void appTheme_definesSystemBarsAndBrand() throws Exception {
        File themes = new File(resDir, "values/themes.xml");
        assertTrue("缺少 themes.xml", themes.exists());
        String xml = read(themes);
        assertTrue("AppTheme 未定义 colorPrimary", xml.contains("<item name=\"colorPrimary\">"));
        assertTrue("AppTheme 未处理状态栏", xml.contains("android:statusBarColor"));
        assertTrue("AppTheme 未处理浅色状态栏图标", xml.contains("android:windowLightStatusBar"));
        assertTrue("AppTheme 未处理导航栏", xml.contains("android:navigationBarColor"));
        assertTrue("AppTheme 未禁用强制反色", xml.contains("android:forceDarkAllowed"));
    }

    // ================= 工具 =================

    private static String resolve(String name, Map<String, String> map) {
        String value = map.get(name);
        assertNotNull("未定义的 token: " + name, value);
        int guard = 0;
        while (value.startsWith("@color/") && guard++ < 10) {
            value = map.get(value.substring("@color/".length()));
            assertNotNull("token 引用链断裂", value);
        }
        return value;
    }

    private static double contrast(String hexFg, String hexBg) {
        double l1 = luminance(hexFg);
        double l2 = luminance(hexBg);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double luminance(String hex) {
        String h = hex.replace("#", "");
        if (h.length() == 8) {
            h = h.substring(2); // 丢弃 alpha
        }
        int r = Integer.parseInt(h.substring(0, 2), 16);
        int g = Integer.parseInt(h.substring(2, 4), 16);
        int b = Integer.parseInt(h.substring(4, 6), 16);
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b);
    }

    private static double channel(int c) {
        double s = c / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }
}
