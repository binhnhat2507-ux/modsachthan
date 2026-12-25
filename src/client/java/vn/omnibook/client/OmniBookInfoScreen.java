package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Compact manual using the same high-contrast palette as the redesigned main screen. */
public final class OmniBookInfoScreen extends Screen {
    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 236;
    private static final int TEXT = 0xFFF5F7FB;
    private static final int MUTED = 0xFFB8C4D5;
    private static final int GOLD = 0xFFFFD166;
    private static final int[] PAGE_COLORS = {0xFFFF7B72, 0xFF75C8FF, 0xFF65D6A3, 0xFFC6A0FF};
    private static final String[][] PAGES = {
            {
                    "NĂNG LỰC CƠ BẢN",
                    "Sát thương: chọn hệ số từ x1 đến x30.",
                    "Thân pháp: tăng tốc độ di chuyển x1 đến x5.",
                    "Khai thác: tăng tốc độ đào x1 đến x20.",
                    "Ba năng lực kéo dài 500 giây, hồi chiêu 60 giây.",
                    "Bảo hộ: miễn sát thương trong 200 giây.",
                    "Hồi chiêu Bảo hộ: 100 giây sau khi kết thúc."
            },
            {
                    "VŨ KHÍ & VẬT PHẨM",
                    "Cầm sách ở tay trái để bật các nội tại.",
                    "Rìu: sát thương cận chiến nhân x3.",
                    "Kiếm: sát thương cận chiến nhân x10.",
                    "Cuốc chim: tốc độ đào nhân x3.",
                    "Quặng kim cương/vàng: nhận x10 vật phẩm.",
                    "Tự nhặt vật phẩm trong phạm vi 6 block.",
                    "Đồ do chính bạn ném ra sẽ không bị hút lại."
            },
            {
                    "NGƯNG ĐỌNG & CỔNG KHÔNG GIAN",
                    "G - Ngưng Đọng: đóng băng sinh vật trong vùng",
                    "tròn 10–50 block (không gồm người chơi).",
                    "Hiệu lực trong 20 giây; hồi chiêu 30 giây.",
                    "H - Xé Rách: mở cổng trong 15 giây.",
                    "Chỉnh khoảng cách từ 1 đến 100 block.",
                    "Ô cổng là số 1; chọn 10 đến đúng block thứ 10.",
                    "Tính theo hướng nhìn ngang; không dò địa hình",
                    "hoặc va chạm tại vị trí đến."
            },
            {
                    "KHO SÁCH & CẬN TỬ",
                    "Kho riêng có 128 ô trên 3 trang.",
                    "Đồ trong kho được lưu riêng theo từng người chơi.",
                    "Vật phẩm trong kho không mất khi chết.",
                    "Cận tử: khi cầm sách tay trái và sắp chết,",
                    "bạn được cứu với nửa tim và bất tử 30 giây.",
                    "Hồi chiêu 15 phút sau khi hiệu ứng kết thúc.",
                    "Không cứu khỏi hư không hoặc lệnh /kill."
            }
    };

    private int page;

    public OmniBookInfoScreen() {
        super(Component.literal("OmniBook — Hướng dẫn"));
    }

    private int left() { return Math.max(6, (width - PANEL_WIDTH) / 2); }
    private int top() { return Math.max(6, (height - PANEL_HEIGHT) / 2); }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        Button previous = Button.builder(Component.literal("◀ TRƯỚC"), b -> turn(-1))
                .bounds(x + 12, y + 202, 76, 20).build();
        previous.active = page > 0;
        addRenderableWidget(previous);
        Button next = Button.builder(Component.literal("SAU ▶"), b -> turn(1))
                .bounds(x + 96, y + 202, 76, 20).build();
        next.active = page < PAGES.length - 1;
        addRenderableWidget(next);
        addRenderableWidget(Button.builder(Component.literal("QUAY LẠI SÁCH"), b ->
                        Minecraft.getInstance().gui.setScreen(new OmniBookScreen()))
                .bounds(x + 184, y + 202, 144, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();
        g.fill(0, 0, width, height, 0xB9000000);
        panel(g, x, y, PANEL_WIDTH, PANEL_HEIGHT,
                0xFF080D14, 0xFF111A26, 0xFF52657B, 0xFF8298B1);
        panel(g, x + 10, y + 10, PANEL_WIDTH - 20, 24,
                0xFF0A111B, 0xFF1B2939, 0xFF3B536D, 0xFF7087A0);
        g.centeredText(font, Component.literal("CẨM NANG OMNIBOOK"), x + PANEL_WIDTH / 2, y + 18, GOLD);
        g.fill(x + 14, y + 43, x + 17, y + 188, PAGE_COLORS[page]);
        g.text(font, Component.literal(PAGES[page][0]), x + 27, y + 47, TEXT);
        for (int i = 1; i < PAGES[page].length; i++) {
            g.text(font, Component.literal(PAGES[page][i]), x + 27, y + 48 + i * 16, MUTED);
        }
        String pageLabel = "TRANG " + (page + 1) + " / " + PAGES.length;
        g.text(font, Component.literal(pageLabel), x + PANEL_WIDTH - 14 - font.width(pageLabel), y + 184, GOLD);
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
    public boolean isPauseScreen() { return false; }
}
