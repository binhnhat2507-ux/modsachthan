package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Short in-book manual with the same parchment-and-leather visual language as the main screen. */
public final class OmniBookInfoScreen extends Screen {
    private static final int[] PAGE_COLORS = {0xFFB94A3A, 0xFF3977A9, 0xFF258A87, 0xFF7652A5, 0xFF477B35};
    private static final String[][] PAGES = {
            {
                    "KỸ NĂNG KÍCH HOẠT",
                    "Sức mạnh: sát thương x1 đến x10.",
                    "Thân pháp: tốc độ x1 đến x5.",
                    "Khai thác: tốc độ đào x1 đến x20.",
                    "Ba kỹ năng kéo dài 500 giây,",
                    "hồi chiêu 60 giây sau khi kết thúc.",
                    "Bảo hộ: bất tử 200 giây,",
                    "hồi chiêu 100 giây sau khi kết thúc."
            },
            {
                    "SỨC MẠNH KHI CẦM TAY TRÁI",
                    "Cuốc chim đào nhanh x3.",
                    "Đào quặng kim cương và vàng: x10",
                    "(trừ khi dùng Silk Touch).",
                    "Rìu đánh cận chiến: sát thương x3.",
                    "Mang giày: nhận Slow Falling.",
                    "Các hệ số sát thương được nhân với nhau."
            },
            {
                    "TỰ THU VẬT PHẨM & KHO",
                    "Tự nhặt vật phẩm trong phạm vi 6 ô.",
                    "Đồ bạn tự ném ra không bị hút lại.",
                    "Kho sách có 128 ô trên 3 trang.",
                    "Vật phẩm trong kho được giữ khi chết.",
                    "Không thể cất chính quyển sách."
            },
            {
                    "CẬN TỬ",
                    "Khi nhận đòn chí mạng lúc cầm sách tay trái,",
                    "bạn được cứu với nửa tim và bất tử 30 giây.",
                    "Hồi chiêu 15 phút, tính từ khi hiệu ứng hết.",
                    "Không cứu được khi rơi vào hư không",
                    "hoặc khi bị lệnh /kill."
            },
            {
                    "KỸ NĂNG TU LUYỆN (TAY TRÁI)",
                    "G - Uy Áp: làm chậm sinh vật 20 giây,",
                    "hồi chiêu 30 giây sau khi kết thúc.",
                    "H - Xé Rách Không Gian: mở cổng 15 giây,",
                    "bước qua để dịch chuyển.",
                    "J - Đạp Không Mà Đi: bật/tắt bay.",
                    "Hoặc bấm nút TU LUYỆN trong sách."
            }
    };

    private int page;
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 190;

    public OmniBookInfoScreen() {
        super(Component.literal("OmniBook — Hướng dẫn"));
    }

    private int left() { return Math.max(4, (width - PANEL_WIDTH) / 2); }
    private int top() { return Math.max(4, (height - PANEL_HEIGHT) / 2); }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        Button previous = Button.builder(Component.literal("◀ TRƯỚC"), b -> turn(-1))
                .bounds(x + 12, y + 162, 66, 20).build();
        previous.active = page > 0;
        addRenderableWidget(previous);
        Button next = Button.builder(Component.literal("SAU ▶"), b -> turn(1))
                .bounds(x + 118, y + 162, 66, 20).build();
        next.active = page < PAGES.length - 1;
        addRenderableWidget(next);
        addRenderableWidget(Button.builder(Component.literal("QUAY LẠI SÁCH"),
                        b -> Minecraft.getInstance().gui.setScreen(new OmniBookScreen()))
                .bounds(x + 190, y + 162, 98, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();
        panel(g, x, y, PANEL_WIDTH, PANEL_HEIGHT, 0xFF2B170F, 0xFF4A2918, 0xFFB88335, 0xFFE5BD69);
        panel(g, x + 6, y + 6, PANEL_WIDTH - 12, PANEL_HEIGHT - 12,
                0xFFD5B783, 0xFFE9D3A7, 0xFFB88335, 0xFFE5BD69);
        panel(g, x + 12, y + 12, PANEL_WIDTH - 24, 22, 0xFF2B170F, 0xFF4A2918,
                0xFFB88335, 0xFFE5BD69);
        g.centeredText(font, Component.literal("CẨM NANG OMNIBOOK"), x + PANEL_WIDTH / 2, y + 20, 0xFFFFD77A);
        g.fill(x + 18, y + 43, x + 282, y + 44, 0xFFB78A4D);
        g.fill(x + 18, y + 48, x + 21, y + 154, PAGE_COLORS[page]);
        g.text(font, Component.literal(PAGES[page][0]), x + 30, y + 51, 0xFF49301D);
        for (int i = 1; i < PAGES[page].length; i++) {
            g.text(font, Component.literal(PAGES[page][i]), x + 30, y + 54 + i * 12, 0xFF60462C);
        }
        g.centeredText(font, Component.literal((page + 1) + " / " + PAGES.length),
                x + 98, y + 168, 0xFFE3C58D);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    private void panel(GuiGraphicsExtractor g, int x, int y, int w, int h,
                       int shadow, int fill, int border, int highlight) {
        g.fill(x, y, x + w, y + h, shadow);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, border);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        g.fill(x + 3, y + 3, x + w - 3, y + 4, highlight);
    }

    private void turn(int delta) {
        page = Math.max(0, Math.min(PAGES.length - 1, page + delta));
        rebuildWidgets();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
