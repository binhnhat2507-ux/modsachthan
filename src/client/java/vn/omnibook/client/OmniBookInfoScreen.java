package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Responsive manual with bounded text layout and mouse-wheel scrolling on small screens. */
public final class OmniBookInfoScreen extends Screen {
    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 236;
    private static final int TEXT = 0xFFF5F7FB;
    private static final int MUTED = 0xFFB8C4D5;
    private static final int GOLD = 0xFFFFD166;
    private static final int[] PAGE_COLORS = {0xFFFF7B72, 0xFF75C8FF, 0xFF65D6A3, 0xFFC6A0FF, 0xFFFFD166};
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
                    "G - Ngưng Đọng: đóng băng quái thù địch,",
                    "projectile và TNT trong vùng tròn 10–50 block.",
                    "Không đóng băng người chơi/xe chở người chơi.",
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
            },
            {
                    "KỸ NĂNG ĐẶC BIỆT",
                    "Truy Vết: phát sáng sinh vật trong hình cầu 50 block.",
                    "Hiệu lực 50 giây; hồi chiêu 20 giây.",
                    "Diệt Sát: tiêu diệt sinh vật trong hình cầu 50 block.",
                    "Bỏ qua người chơi/giá treo áo giáp; hồi chiêu 30 giây.",
                    "Ẩn Thân: tàng hình, miễn sát thương từ quái thù địch.",
                    "Hiệu lực 100 giây; hồi chiêu 50 giây.",
                    "Hồi Phục: hồi đầy máu, thanh tẩy hiệu ứng xấu 200 giây.",
                    "Hồi chiêu 50 giây. Cầm sách tay trái để kích hoạt."
            }
    };

    private int page;
    private int scrollOffset;
    private List<String> wrappedLines = List.of();

    public OmniBookInfoScreen() {
        super(Component.literal("OmniBook — Hướng dẫn"));
    }

    private int panelWidth() { return Math.max(1, Math.min(PANEL_WIDTH, width - 12)); }
    private int panelHeight() { return Math.max(1, Math.min(PANEL_HEIGHT, height - 12)); }
    private int left() { return Math.max(0, (width - panelWidth()) / 2); }
    private int top() { return Math.max(0, (height - panelHeight()) / 2); }

    @Override
    protected void init() {
        updateWrappedLines();
        int x = left();
        int y = top();
        int w = panelWidth();
        int h = panelHeight();

        int innerWidth = Math.max(3, w - 16);
        int gap = 4;
        int sideWidth = Math.max(1, Math.min(54, (innerWidth - gap * 2) / 3));
        int backWidth = Math.max(1, innerWidth - sideWidth * 2 - gap * 2);
        Button previous = Button.builder(Component.literal(w < 190 ? "←" : "TRƯỚC"), b -> turn(-1))
                .bounds(x + 8, y + h - 27, sideWidth, 18).build();
        previous.active = page > 0;
        addRenderableWidget(previous);
        Button next = Button.builder(Component.literal(w < 190 ? "→" : "SAU"), b -> turn(1))
                .bounds(x + 8 + sideWidth + gap, y + h - 27, sideWidth, 18).build();
        next.active = page < PAGES.length - 1;
        addRenderableWidget(next);
        String backLabel = w < 100 ? "×" : w < 230 ? "SÁCH" : "QUAY LẠI";
        addRenderableWidget(Button.builder(Component.literal(backLabel), b ->
                        Minecraft.getInstance().gui.setScreen(new OmniBookScreen()))
                .bounds(x + 8 + sideWidth * 2 + gap * 2, y + h - 27, backWidth, 18).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();
        int w = panelWidth();
        int h = panelHeight();
        g.fill(0, 0, width, height, 0xB9000000);
        panel(g, x, y, w, h, 0xFF080D14, 0xFF111A26, 0xFF52657B, 0xFF8298B1);
        panel(g, x + 8, y + 8, w - 16, 24,
                0xFF0A111B, 0xFF1B2939, 0xFF3B536D, 0xFF7087A0);
        String bookTitle = "CẨM NANG OMNIBOOK";
        while (!bookTitle.isEmpty() && font.width(bookTitle) > w - 12) {
            bookTitle = bookTitle.substring(0, bookTitle.length() - 1);
        }
        g.centeredText(font, Component.literal(bookTitle), x + w / 2, y + 16, GOLD);
        int markerBottom = Math.max(y + 44, y + h - 39);
        g.fill(x + 12, y + 43, x + 15, markerBottom, PAGE_COLORS[page]);
        String heading = PAGES[page][0];
        int headingWidth = Math.max(24, w - 30);
        while (!heading.isEmpty() && font.width(heading) > headingWidth) {
            heading = heading.substring(0, heading.length() - 1);
        }
        g.text(font, Component.literal(heading), x + 22, y + 45, TEXT);

        int maxVisible = Math.max(1, (h - 112) / 12);
        int bodyTop = y + 63;
        int lineEnd = Math.min(wrappedLines.size(), scrollOffset + maxVisible);
        for (int i = scrollOffset; i < lineEnd; i++) {
            g.text(font, Component.literal(wrappedLines.get(i)), x + 22, bodyTop + (i - scrollOffset) * 12, MUTED);
        }

        boolean hasMore = wrappedLines.size() > maxVisible;
        String pageLabel = w < 110 ? (page + 1) + "/" + PAGES.length
                : w < 190 ? "TRANG " + (page + 1) + "/" + PAGES.length + (hasMore ? " · ↓" : "")
                : "TRANG " + (page + 1) + " / " + PAGES.length + (hasMore ? "  ·  CUỘN CHUỘT" : "");
        g.text(font, Component.literal(pageLabel), x + w - 12 - font.width(pageLabel), y + h - 42, GOLD);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    private void updateWrappedLines() {
        int maxWidth = Math.max(32, panelWidth() - 42);
        List<String> lines = new ArrayList<>();
        for (int i = 1; i < PAGES[page].length; i++) {
            wrap(PAGES[page][i], maxWidth, lines);
        }
        wrappedLines = lines;
        int visible = Math.max(1, (panelHeight() - 112) / 12);
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, wrappedLines.size() - visible)));
    }

    private void wrap(String text, int maxWidth, List<String> output) {
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && font.width(candidate) > maxWidth) {
                output.add(line.toString());
                line.setLength(0);
                line.append(word);
            } else {
                if (!line.isEmpty()) line.append(' ');
                line.append(word);
            }
        }
        if (!line.isEmpty()) output.add(line.toString());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int visible = Math.max(1, (panelHeight() - 112) / 12);
        int maxOffset = Math.max(0, wrappedLines.size() - visible);
        if (maxOffset == 0) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        int delta = scrollY > 0 ? -2 : 2;
        int next = Math.max(0, Math.min(maxOffset, scrollOffset + delta));
        if (next == scrollOffset) return true;
        scrollOffset = next;
        return true;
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
        scrollOffset = 0;
        rebuildWidgets();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
