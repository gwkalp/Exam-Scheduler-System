package com.mycompany.yazlab1.front;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Sınıf oturma düzenini ve öğrencilerin yerleşimini görselleştiren özel JPanel.
 */
public class SeatingPanel extends JPanel {
    private List<String> students;
    private int classroomCapacity;
    private final int COLS = 10; // Sınıf düzeni: Her sırada 10 masa
    private final int ROW_HEIGHT = 40; // Masa yüksekliği
    private final int COL_WIDTH = 80;  // Masa genişliği
    private final int SEATING_GAP = 5;
    private int en;      // Masa Eni (Sütun)
    private int boy;     // Masa Boyu (Satır)
    private int yapi;    // Masa Yapısı (Grup)
    
    // Sabitler (Koridor/Masa Boyutları)
    private final int MAX_DRAWING_WIDTH = 1150;
    private final int MASA_WIDTH = 70;
    private final int MASA_HEIGHT = 40;
    private final int KORIDOR_WIDTH = 15; // JTable'daki boş sütun genişliği
    private final int KORIDOR_HEIGHT = 15; // JTable'daki boş satır yüksekliği
    private final int PADDING = 20; // Başlangıç kenar boşluğu
    private final Color KORIDOR_COLOR = new Color(71, 92, 115);
    
private int MASA_WIDTH_DYNAMIC = 70; // Dinamik olarak hesaplanacak
    private int KORIDOR_WIDTH_DYNAMIC = 15;
// Sizin koyu renginiz// Masalar arası boşluk

    public SeatingPanel() {
     this.students = List.of();
        this.classroomCapacity = 0;
        this.en = 0; this.boy = 0; this.yapi = 0; // Yeni başlatma
        setBackground(new Color(71, 92, 115));
        setDoubleBuffered(true);
    }

    /**
     * Yerleştirilecek öğrencileri ve dersliğin toplam kapasitesini ayarlar.
     * @param students Yerleştirilecek öğrenci numaraları listesi.
     * @param capacity Seçilen dersliğin kapasitesi.
     */
public void setSeatingData(List<String> students, int capacity, int en, int boy, int yapi) {
        this.students = students != null ? students : List.of();
        this.classroomCapacity = capacity;
        this.en = en;
        this.boy = boy;
        this.yapi = yapi; // Yeni boyutları kaydet
        
        revalidate();
        repaint();
    }

private void calculateDynamicDimensions() {
        if (en == 0 || yapi == 0) return;
        
        // JTable'daki toplam sütun sayısı
        int totalJTableCols = (en * yapi) + yapi - 1; // n masa, yapi-1 koridor
        
        // Koridor sütun sayısı: yapi - 1
        int corridorCount = yapi - 1;
        // Masa/Yerleşim sütun sayısı: en * yapi
        int masaCellCount = en * yapi; 
        
        // Eğer JTable mantığı (column % (yapi + 1) == yapi) ise:
        // totalJTableCols = (en * yapi) + en - 1; // Sizin orijinal kodunuzdaki tanım buydu.
        // Bu, her yapi masadan sonra en kadar boşluk bıraktığı anlamına gelir.
        
        // JTable Mantığınızı temel alalım: columnCount = (Coordinator.en * Coordinator.yapi) + Coordinator.en - 1;
        
        // Masa Hücresi (en * yapi)
        // Ara Koridor Hücresi (en - 1) 
        int totalDrawingCols = (en * yapi) + (yapi > 0 ? yapi - 1 : 0); // Yerleşim hücresi sayısı
        
        // Dinamik hesaplama için doğru formül:
        int numMasaBlocks = en * yapi; // Toplam masa sayısı
        int numKoridorBlocks = yapi - 1; // Masa grupları arasındaki koridor sayısı
        
        // Toplam Genişlik = (Masa Hücreleri * MASA_WIDTH) + (Koridor Hücreleri * KORIDOR_WIDTH)
        
        // Basitleştirilmiş Dinamik Hesaplama:
        // Toplam çizim alanının %90'ını masalara, %10'unu koridorlara ayıralım (Oran: 9:1)
        int totalUnits = numMasaBlocks * 9 + numKoridorBlocks * 1;
        
        double unitWidth = (double) MAX_DRAWING_WIDTH / totalUnits;
        
        MASA_WIDTH_DYNAMIC = (int) Math.round(unitWidth * 9);
        KORIDOR_WIDTH_DYNAMIC = (int) Math.round(unitWidth * 1);
        
        if (MASA_WIDTH_DYNAMIC <= 0) MASA_WIDTH_DYNAMIC = 70;
        if (KORIDOR_WIDTH_DYNAMIC <= 0) KORIDOR_WIDTH_DYNAMIC = 15;
    }

private int calculateTotalColumns() {
        // Toplam Masa Hücresi Sayısı: Her ana sütunda yapi kadar masa. Yatayda en kadar ana sütun var.
        int totalMasaCells = en * yapi;
        int totalKoridorCells = en - 1;

        int totalCols = (en * yapi) + (en - 1); 
        
        // SON KORİDORU EKLE
        return totalCols + 1; 
    }

@Override
protected void paintComponent(Graphics g) {
   super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;
    // ... (Ayarlar) ...

    if (boy == 0 || en == 0 || yapi == 0) return;
    calculateDynamicDimensions(); 

    // YENİ TOPLAM SÜTUN SAYISI ÇAĞRISI
    int totalJTableRows = (2 * boy) - 1; 
    int totalJTableCols = calculateTotalColumns(); 
    
    int currentX = PADDING;
    int currentY = PADDING + 40; 
    int currentStudentIndex = 0; 
    
    // Sayaçları sıfırla
    int deskCellCounterInGroup = 0; 
    
    // ... (Tahta Çizimi Kodunuz Aynı Kalır) ...

    // JTable Mantığıyla Hücreleri Tek Tek Çizme
    for (int r = 0; r < totalJTableRows; r++) {
        currentX = PADDING; 
        deskCellCounterInGroup = 0; // Her satır başlangıcında sıfırla

        boolean isRowCorridor = (r % 2 == 1);
        int cellHeight = isRowCorridor ? KORIDOR_HEIGHT : MASA_HEIGHT;
        
        for (int c = 0; c < totalJTableCols; c++) {
            
            // KORİDOR TESPİTİ
            
            // 1. Ara Koridorlar (Yatayda her masa bloğu arasındakiler)
            // c + 1, her (en*yapi) kuralını takip etmeli. Ama sizin JTable mantığınız farklıydı.
            
            // Eski JTable Mantığı: (c % (yapi + 1) == yapi)
            // ŞİMDİ YENİ MANTIK: Her masa bloğu arasındaki koridoru (en - 1) sayısıyla ve son sütunu koridor olarak alıyoruz.
            
            // Masa Hücresi Sayısı = en * yapi. Ara koridor sayısı = en - 1
            int masaCellCount = en * yapi; 
            int araKoridorCount = en - 1;
            
            // Hangi sütun tipi?
            boolean isMasaCell;
            
            // Son sütun her zaman koridordur (istenen kural)
            if (c == totalJTableCols - 1) {
                isMasaCell = false; // Son sütun Koridor
            } else {
                // Diğer sütunlar arasında ara koridorları hesapla
                // Bu, c'nin masa mı yoksa ara koridor mu olduğunu belirler.
                isMasaCell = (c - (c / (yapi + 1))) % yapi != 0; 
                
                // Basitleştirilmiş: Her (yapi) masa çizildikten sonra bir koridor çiz.
                // totalJTableCols zaten bunu kapsıyor olmalıydı.
                
                // MASA VE ARA KORİDORLAR: JTable yapınızın en zor kısmı burası.
                // En güvenilir kural: Sütun sayacını kullanarak hangi tipte olduğunu bul.
                
                // Eğer her (yapi) masadan sonra bir ara koridor varsa:
                int posInGroup = c % (yapi + 1);
                isMasaCell = posInGroup < yapi;
            }
            
            boolean isJTableCorridorColumn = !isMasaCell;
            
            int cellWidth = isJTableCorridorColumn ? KORIDOR_WIDTH_DYNAMIC : MASA_WIDTH_DYNAMIC;
            
            boolean isCorridor = isRowCorridor || isJTableCorridorColumn;

            if (isCorridor) {
                // KORİDOR HÜCRESİ (BOYAMA)
                g2d.setColor(KORIDOR_COLOR);
                g2d.fillRect(currentX, currentY, cellWidth, cellHeight);
                
            } else {
                // MASA HÜCRESİ
                
                // MASA POZİSYON KONTROLÜ (Dolu-Boş-Dolu Kuralı)
                // deskCellCounterInGroup'u sadece masa hücrelerinde (isMasaCell true iken) takip et
                
                // Masa hücresinin (gruptaki) sırası (0 tabanlı)
                int groupPosition = deskCellCounterInGroup % yapi; 
                
                // shouldPlaceStudent kuralı: 0, 2, 4... pozisyonlarına öğrenci yerleştir.
                // groupPosition tek ise (1, 3, 5...) boş bırak.
                boolean shouldPlaceStudent = (groupPosition % 2 == 0); 
                
                // MASA SAYACINI ARTIR (Sadece Masa Hücresinde)
                deskCellCounterInGroup++;

                if (shouldPlaceStudent && currentStudentIndex < students.size()) { 
                    
                   // DOLU MASA (Yeşil)
    g2d.setColor(new Color(150, 255, 150)); 
    g2d.fillRect(currentX, currentY, cellWidth, cellHeight);
    
    // Masanın etrafına çerçeve çiz
    g2d.setColor(Color.BLACK);
    g2d.drawRect(currentX, currentY, cellWidth, cellHeight);
    
    // ----------------------------------------------------
    // ÖĞRENCİ ID'SİNİ YAZMA KISMI (BURASI KRİTİK)
    // ----------------------------------------------------
    String studentId = students.get(currentStudentIndex);
    
    // 1. Yazı Rengi: Yeşil üzerine siyah veya koyu renk seçilmeli.
    g2d.setColor(Color.BLACK); // Siyah ile yazmayı deneyelim
    
    // 2. Font Ayarı: Yazının boyutu ve tipi
    g2d.setFont(new Font("SansSerif", Font.BOLD, 10)); 
    FontMetrics fm = g2d.getFontMetrics();
    
    // 3. Koordinat Hesaplama: Hücrenin tam ortasına çizilmeli.
    // X Koordinatı: Hücre genişliğinden yazı genişliğini çıkarıp 2'ye böl (yatay ortalama)
    int xPos = currentX + (cellWidth - fm.stringWidth(studentId)) / 2; 
    
    // Y Koordinatı: Hücre yüksekliğinden font metriklerini kullanarak dikey ortalama
    // (g2d.getAscent() / 2) kısmı, metnin tam merkezlenmesi için önemli
    int yPos = currentY + cellHeight / 2 + fm.getAscent() / 2;
    
    g2d.drawString(studentId, xPos, yPos);
    // ----------------------------------------------------
    
    currentStudentIndex++; // Sadece yerleştirilen öğrenciyi say// Sadece yerleştirilen öğrenciyi say
                } else {
                    // BOŞ MASA (Beyaz/Gri - Kural gereği boş bırakılan)
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect(currentX, currentY, cellWidth, cellHeight);
                }
                
                // Masanın etrafına çerçeve çiz
                g2d.setColor(Color.BLACK);
                g2d.drawRect(currentX, currentY, cellWidth, cellHeight);
            }
            
            currentX += cellWidth;
        }
        
        currentY += cellHeight;
    }
    
    setPreferredSize(new Dimension(currentX + PADDING, currentY + PADDING));
}
}