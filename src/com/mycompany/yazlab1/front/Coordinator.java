/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.yazlab1.front;
// ===== 3rd-party =====
import com.toedter.calendar.JDateChooser;

// ===== AWT / Swing =====
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import com.github.lgooddatepicker.components.CalendarPanel;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfWriter;
import com.toedter.calendar.JCalendar;
import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

// ===== SQL (Date import ETME!) =====
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// ===== Time / Date =====
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;  // JDateChooser#getDate() için (util.Date)

// ===== Collections =====
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// ===== IO =====
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.Locale;

// ===== Apache POI =====
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;   // .xls
import org.apache.poi.xssf.usermodel.XSSFWorkbook;   // .xlsx

// (İhtiyacın varsa CellType sabitleri)
import static org.apache.poi.ss.usermodel.CellType.BOOLEAN;
import static org.apache.poi.ss.usermodel.CellType.NUMERIC;
import static org.apache.poi.ss.usermodel.CellType.STRING;
import org.jdesktop.swingx.JXMonthView;
import org.jdesktop.swingx.calendar.DateSelectionModel;

public class Coordinator extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Coordinator.class.getName());

    boolean ogr1 = false;
    boolean ders1 = false;
    public static int en;
    public static int boy;
    public static int yapi;
    public static String sinifadi;
    private SeatingPanel seatingPanel;
    private java.util.Map<String, java.util.List<ExamSchedulerPg.Scheduled>> scheduledExamsByCode;
    

    // 1) final alanı NULL ile başlatma; constructor'da değer ver
    private final String currentUserDepartment;
    public record ClassroomPlacement(String classroomName, List<String> studentIds) {}


private java.util.Map<String, ClassroomPlacement> currentPlacementMap;
private java.util.Map<String, ClassroomPlacement> calculatePlacement(
    List<String> allStudents, 
    List<String> scheduledRoomNames, 
    List<ExamSchedulerPg.Classroom> allClassrooms) {
    
    java.util.Map<String, Integer> roomCapacities = allClassrooms.stream()
        .collect(java.util.stream.Collectors.toMap(
            ExamSchedulerPg.Classroom::name, 
            ExamSchedulerPg.Classroom::capacity
        ));
        
    java.util.Map<String, ClassroomPlacement> placementMap = new java.util.HashMap<>();
    
    int studentIndex = 0;
    
    // Dersliğin kapasitesine göre öğrencileri sırayla yerleştir
    for (String roomName : scheduledRoomNames) {
        int capacity = roomCapacities.getOrDefault(roomName, 0);
        
        if (capacity > 0) {
            int studentsRemaining = allStudents.size() - studentIndex;
            int countToTake = Math.min(capacity, studentsRemaining);
            
            if (countToTake > 0) {
                // Sadece yerleştirilecek öğrencilerin listesini al
                List<String> seatedStudents = allStudents.subList(studentIndex, studentIndex + countToTake);
                
                // Kaydı haritaya ekle
                placementMap.put(roomName, new ClassroomPlacement(roomName, seatedStudents));
                
                // Başlangıç indeksini güncelle
                studentIndex += countToTake;
            } else {
                // Öğrenci kalmadıysa boş bir kayıt ekleyebiliriz (veya eklemeyebiliriz)
                placementMap.put(roomName, new ClassroomPlacement(roomName, java.util.List.of()));
            }
        }
        
        // Tüm öğrenciler yerleştirilmişse döngüden çık
        if (studentIndex >= allStudents.size()) {
            break;
        }
    }
    
    return placementMap;
}

    // 2) Departman alan constructor (LOGIN'den departmanı geçir)
    public Coordinator(String department) {
        this.currentUserDepartment = department;   // <-- doğru alan adı, doğru atama
        initComponents();
jXMonthView1.setSelectionMode(DateSelectionModel.SelectionMode.MULTIPLE_INTERVAL_SELECTION);
        setTitle("Coordinator - " + department);

        jPanel4.setVisible(false);
        jButton2.setVisible(false);
        jLabel17.setVisible(true);

        jPanel13.setVisible(false);
        jButton7.setVisible(false);
        

        jPanel6.setVisible(false);
        jButton8.setVisible(false);
       
        
        jPanel17.setVisible(false);
            jButton15.setVisible(false);
            

        jTable2.setRowHeight(40);

        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTableDersClicked(evt);
            }
        });
        
    }
    
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuItem1 = new javax.swing.JMenuItem();
        jPanel11 = new javax.swing.JPanel();
        sidebarPanel = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jButton9 = new javax.swing.JButton();
        jLabel21 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jButton7 = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jButton8 = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jButton11 = new javax.swing.JButton();
        jPanel17 = new javax.swing.JPanel();
        jButton15 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jButton3 = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        jTextField10 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jLabel26 = new javax.swing.JLabel();
        jButton10 = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel16 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jTextField12 = new javax.swing.JTextField();
        jButton16 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jPanel15 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTableDersSecimi = new javax.swing.JTable();
        jButton4 = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jXMonthView1 = new org.jdesktop.swingx.JXMonthView();
        jPanel14 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        jButton14 = new javax.swing.JButton();
        jPanelSeatingContainer = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jComboBoxExam = new javax.swing.JComboBox<>();
        jComboBoxClassroom = new javax.swing.JComboBox<>();
        jButton12 = new javax.swing.JButton();
        jButton13 = new javax.swing.JButton();

        jMenuItem1.setText("jMenuItem1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        sidebarPanel.setBackground(new java.awt.Color(42, 57, 80));

        jLabel17.setBackground(new java.awt.Color(255, 102, 102));
        jLabel17.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 204, 153));
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("SINAV PROGRAMI SISTEMI");

        jPanel4.setBackground(new java.awt.Color(71, 92, 115));
        jPanel4.setPreferredSize(new java.awt.Dimension(0, 55));

        jButton2.setBackground(new java.awt.Color(90, 113, 135));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(240, 240, 240));
        jButton2.setText("   DERS LİSTESİ");
        jButton2.setBorder(null);
        jButton2.setContentAreaFilled(false);
        jButton2.setFocusPainted(false);
        jButton2.setFocusable(false);
        jButton2.setOpaque(true);
        jButton2.setPreferredSize(new java.awt.Dimension(38, 100));
        jButton2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton2MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton2MouseReleased(evt);
            }
        });
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel1.setBackground(new java.awt.Color(71, 92, 115));

        jButton5.setBackground(new java.awt.Color(90, 113, 135));
        jButton5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton5.setForeground(new java.awt.Color(240, 240, 240));
        jButton5.setText("   DERSLIK EKLE");
        jButton5.setBorder(null);
        jButton5.setBorderPainted(false);
        jButton5.setContentAreaFilled(false);
        jButton5.setFocusPainted(false);
        jButton5.setFocusable(false);
        jButton5.setOpaque(true);
        jButton5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton5MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton5MouseReleased(evt);
            }
        });
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(71, 92, 115));

        jButton1.setBackground(new java.awt.Color(90, 113, 135));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(240, 240, 240));
        jButton1.setText("   ÖĞRENCİ LİSTESİ YÜKLE");
        jButton1.setBorder(null);
        jButton1.setContentAreaFilled(false);
        jButton1.setFocusPainted(false);
        jButton1.setFocusable(false);
        jButton1.setOpaque(true);
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton1MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton1MouseReleased(evt);
            }
        });
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 43, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(71, 92, 115));

        jButton9.setBackground(new java.awt.Color(90, 113, 135));
        jButton9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton9.setForeground(new java.awt.Color(240, 240, 240));
        jButton9.setText("   ÇIKIŞ YAP");
        jButton9.setBorder(null);
        jButton9.setContentAreaFilled(false);
        jButton9.setFocusPainted(false);
        jButton9.setFocusable(false);
        jButton9.setOpaque(true);
        jButton9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton9MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton9MouseReleased(evt);
            }
        });
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jLabel21.setBackground(new java.awt.Color(71, 92, 115));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(130, 130, 130))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton9, javax.swing.GroupLayout.DEFAULT_SIZE, 43, Short.MAX_VALUE)
                    .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jPanel13.setBackground(new java.awt.Color(71, 92, 115));
        jPanel13.setPreferredSize(new java.awt.Dimension(0, 55));

        jButton7.setBackground(new java.awt.Color(90, 113, 135));
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton7.setForeground(new java.awt.Color(240, 240, 240));
        jButton7.setText("   ÖĞRENCİ LİSTESİ");
        jButton7.setBorder(null);
        jButton7.setContentAreaFilled(false);
        jButton7.setFocusPainted(false);
        jButton7.setFocusable(false);
        jButton7.setOpaque(true);
        jButton7.setPreferredSize(new java.awt.Dimension(38, 100));
        jButton7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton7MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton7MouseReleased(evt);
            }
        });
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel6.setBackground(new java.awt.Color(71, 92, 115));
        jPanel6.setPreferredSize(new java.awt.Dimension(0, 55));

        jButton8.setBackground(new java.awt.Color(90, 113, 135));
        jButton8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton8.setForeground(new java.awt.Color(240, 240, 240));
        jButton8.setText("   SINAV PROGRAMI OLUŞTUR");
        jButton8.setBorder(null);
        jButton8.setContentAreaFilled(false);
        jButton8.setFocusPainted(false);
        jButton8.setFocusable(false);
        jButton8.setOpaque(true);
        jButton8.setPreferredSize(new java.awt.Dimension(38, 100));
        jButton8.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton8MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton8MouseReleased(evt);
            }
        });
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel8.setBackground(new java.awt.Color(71, 92, 115));

        jButton11.setBackground(new java.awt.Color(90, 113, 135));
        jButton11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton11.setForeground(new java.awt.Color(240, 240, 240));
        jButton11.setText("   DERSLIK DÜZENLE");
        jButton11.setBorder(null);
        jButton11.setBorderPainted(false);
        jButton11.setContentAreaFilled(false);
        jButton11.setFocusPainted(false);
        jButton11.setFocusable(false);
        jButton11.setOpaque(true);
        jButton11.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton11MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton11MouseReleased(evt);
            }
        });
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton11, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton11, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel17.setBackground(new java.awt.Color(71, 92, 115));
        jPanel17.setPreferredSize(new java.awt.Dimension(0, 55));

        jButton15.setBackground(new java.awt.Color(90, 113, 135));
        jButton15.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton15.setForeground(new java.awt.Color(240, 240, 240));
        jButton15.setText("OTURMA PLANI");
        jButton15.setBorder(null);
        jButton15.setContentAreaFilled(false);
        jButton15.setFocusPainted(false);
        jButton15.setFocusable(false);
        jButton15.setOpaque(true);
        jButton15.setPreferredSize(new java.awt.Dimension(38, 100));
        jButton15.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton15MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton15MouseReleased(evt);
            }
        });
        jButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton15ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton15, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton15, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(71, 92, 115));
        jPanel3.setPreferredSize(new java.awt.Dimension(0, 55));

        jButton3.setBackground(new java.awt.Color(90, 113, 135));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton3.setForeground(new java.awt.Color(240, 240, 240));
        jButton3.setText("   DERS LISTESI YÜKLE");
        jButton3.setBorder(null);
        jButton3.setContentAreaFilled(false);
        jButton3.setFocusPainted(false);
        jButton3.setFocusable(false);
        jButton3.setOpaque(true);
        jButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jButton3MousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jButton3MouseReleased(evt);
            }
        });
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jPanel17, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                        .addComponent(jPanel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                        .addComponent(jPanel13, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                        .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                        .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                        .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel8, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        contentPanel.setLayout(new java.awt.CardLayout());

        jPanel7.setBackground(new java.awt.Color(71, 92, 115));

        jLabel8.setForeground(new java.awt.Color(240, 240, 240));
        jLabel8.setText("DERSLIK ADI");

        jTextField2.setBackground(new java.awt.Color(90, 113, 135));
        jTextField2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jTextField2.setForeground(new java.awt.Color(240, 240, 240));
        jTextField2.setBorder(null);
        jTextField2.setCaretColor(new java.awt.Color(240, 240, 240));

        jLabel9.setForeground(new java.awt.Color(240, 240, 240));
        jLabel9.setText("DERSLIK KODU");

        jTextField1.setBackground(new java.awt.Color(90, 113, 135));
        jTextField1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jTextField1.setForeground(new java.awt.Color(240, 240, 240));
        jTextField1.setBorder(null);
        jTextField1.setCaretColor(new java.awt.Color(240, 240, 240));

        jLabel10.setForeground(new java.awt.Color(240, 240, 240));
        jLabel10.setText("SINAV KAPASITESI");

        jTextField4.setBackground(new java.awt.Color(90, 113, 135));
        jTextField4.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jTextField4.setForeground(new java.awt.Color(240, 240, 240));
        jTextField4.setBorder(null);
        jTextField4.setCaretColor(new java.awt.Color(240, 240, 240));

        jLabel31.setForeground(new java.awt.Color(240, 240, 240));
        jLabel31.setText("ENINE SIRA");

        jTextField10.setBackground(new java.awt.Color(90, 113, 135));
        jTextField10.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jTextField10.setForeground(new java.awt.Color(240, 240, 240));
        jTextField10.setBorder(null);
        jTextField10.setCaretColor(new java.awt.Color(240, 240, 240));

        jLabel11.setForeground(new java.awt.Color(240, 240, 240));
        jLabel11.setText("SIRA YAPISI");

        jTextField6.setBackground(new java.awt.Color(90, 113, 135));
        jTextField6.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jTextField6.setForeground(new java.awt.Color(240, 240, 240));
        jTextField6.setBorder(null);
        jTextField6.setCaretColor(new java.awt.Color(240, 240, 240));
        jTextField6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField6ActionPerformed(evt);
            }
        });

        jLabel12.setForeground(new java.awt.Color(240, 240, 240));
        jLabel12.setText("BOYUNA SIRA");

        jLabel3.setFont(new java.awt.Font("Verdana", 1, 48)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("DERSLIK EKLE");

        jTextField9.setBackground(new java.awt.Color(90, 113, 135));
        jTextField9.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jTextField9.setForeground(new java.awt.Color(240, 240, 240));
        jTextField9.setBorder(null);
        jTextField9.setCaretColor(new java.awt.Color(240, 240, 240));

        jLabel26.setForeground(new java.awt.Color(255, 255, 255));
        jLabel26.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        jButton10.setBackground(new java.awt.Color(165, 73, 70));
        jButton10.setForeground(new java.awt.Color(240, 240, 240));
        jButton10.setText("DERSLIK EKLE");
        jButton10.setBorder(null);
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGap(104, 104, 104)
                                .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 887, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGap(109, 109, 109)
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel7Layout.createSequentialGroup()
                                        .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jButton10, javax.swing.GroupLayout.PREFERRED_SIZE, 547, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 193, Short.MAX_VALUE))
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel7Layout.createSequentialGroup()
                    .addGap(109, 109, 109)
                    .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel7Layout.createSequentialGroup()
                            .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(jPanel7Layout.createSequentialGroup()
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jLabel9)))
                    .addContainerGap(166, Short.MAX_VALUE)))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(187, 187, 187)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton10, javax.swing.GroupLayout.DEFAULT_SIZE, 73, Short.MAX_VALUE)
                    .addComponent(jTextField9)
                    .addComponent(jTextField6, javax.swing.GroupLayout.DEFAULT_SIZE, 73, Short.MAX_VALUE))
                .addGap(18, 50, Short.MAX_VALUE)
                .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(226, 226, 226))
            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel7Layout.createSequentialGroup()
                    .addGap(265, 265, 265)
                    .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel9)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(410, Short.MAX_VALUE)))
        );

        contentPanel.add(jPanel7, "card1");

        jPanel9.setBackground(new java.awt.Color(71, 92, 115));

        jLabel4.setFont(new java.awt.Font("Verdana", 1, 48)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("DERS LISTESI");

        jTable1.setBackground(new java.awt.Color(71, 92, 115));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 642, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        contentPanel.add(jPanel9, "card2");

        jPanel16.setBackground(new java.awt.Color(71, 92, 115));

        jTable2.setBackground(new java.awt.Color(71, 92, 115));
        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(jTable2);

        jLabel28.setFont(new java.awt.Font("Verdana", 1, 48)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(255, 255, 255));
        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel28.setText("DERSLIK ARAT");

        jLabel29.setForeground(new java.awt.Color(255, 255, 255));
        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel29.setText("derslik_id");

        jTextField12.setBackground(new java.awt.Color(90, 113, 135));
        jTextField12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jTextField12.setForeground(new java.awt.Color(240, 240, 240));
        jTextField12.setBorder(null);
        jTextField12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField12ActionPerformed(evt);
            }
        });

        jButton16.setBackground(new java.awt.Color(165, 73, 70));
        jButton16.setForeground(new java.awt.Color(240, 240, 240));
        jButton16.setText("sorgula");
        jButton16.setBorder(null);
        jButton16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton16ActionPerformed(evt);
            }
        });

        jButton6.setText("KAYDET");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel16Layout.createSequentialGroup()
                                .addGap(535, 535, 535)
                                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jButton16, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel16Layout.createSequentialGroup()
                                .addGap(62, 62, 62)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 1133, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 59, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(539, 539, 539)
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel29)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton16, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(131, Short.MAX_VALUE))
        );

        contentPanel.add(jPanel16, "card5");

        jPanel15.setBackground(new java.awt.Color(71, 92, 115));

        jLabel6.setFont(new java.awt.Font("Verdana", 1, 48)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("SINAV PROGRAMI OLUŞTUR");

        jTableDersSecimi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTableDersSecimi);

        jButton4.setText("KAYDET");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Vize", "Final", "Büt" }));

        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Sınav Tipi");

        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Bekleme Süresi (dk):");

        jTextField5.setText("15");
        jTextField5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField5ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jButton4)
                            .addGroup(jPanel15Layout.createSequentialGroup()
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(117, 117, 117)
                                .addComponent(jXMonthView1, javax.swing.GroupLayout.PREFERRED_SIZE, 486, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 97, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(109, 109, 109)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(56, 56, 56)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2)
                    .addComponent(jXMonthView1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(44, 44, 44)
                .addComponent(jButton4)
                .addContainerGap(49, Short.MAX_VALUE))
        );

        contentPanel.add(jPanel15, "card4");

        jPanel14.setBackground(new java.awt.Color(71, 92, 115));

        jLabel5.setFont(new java.awt.Font("Verdana", 1, 48)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("ÖĞRENCİ LISTESI");

        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("öğrenci no");

        jTextField8.setBackground(new java.awt.Color(90, 113, 135));
        jTextField8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jTextField8.setForeground(new java.awt.Color(240, 240, 240));
        jTextField8.setBorder(null);
        jTextField8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField8ActionPerformed(evt);
            }
        });

        jButton14.setBackground(new java.awt.Color(165, 73, 70));
        jButton14.setForeground(new java.awt.Color(240, 240, 240));
        jButton14.setText("sorgula");
        jButton14.setBorder(null);
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                        .addGap(0, 523, Short.MAX_VALUE)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jButton14, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(535, 535, 535))))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(jButton14, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(489, Short.MAX_VALUE))
        );

        contentPanel.add(jPanel14, "card3");

        jPanelSeatingContainer.setBackground(new java.awt.Color(71, 92, 115));

        jLabel13.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("OTURMA DUZENI");

        jComboBoxExam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBoxExam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxExamActionPerformed(evt);
            }
        });

        jComboBoxClassroom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jButton12.setText("Göster");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        jButton13.setText("PDF Çıktı");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanelSeatingContainerLayout = new javax.swing.GroupLayout(jPanelSeatingContainer);
        jPanelSeatingContainer.setLayout(jPanelSeatingContainerLayout);
        jPanelSeatingContainerLayout.setHorizontalGroup(
            jPanelSeatingContainerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelSeatingContainerLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanelSeatingContainerLayout.createSequentialGroup()
                .addGap(80, 80, 80)
                .addComponent(jComboBoxExam, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addComponent(jComboBoxClassroom, javax.swing.GroupLayout.PREFERRED_SIZE, 333, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(jButton13, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(81, Short.MAX_VALUE))
        );
        jPanelSeatingContainerLayout.setVerticalGroup(
            jPanelSeatingContainerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelSeatingContainerLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanelSeatingContainerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBoxExam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBoxClassroom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton12)
                    .addComponent(jButton13))
                .addContainerGap(712, Short.MAX_VALUE))
        );

        contentPanel.add(jPanelSeatingContainer, "card8");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap(299, Short.MAX_VALUE)
                .addComponent(contentPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel11Layout.createSequentialGroup()
                    .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 1270, Short.MAX_VALUE)))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(sidebarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

   private void jTableDersClicked(java.awt.event.MouseEvent evt) {
    int selectedRow = jTable1.getSelectedRow();
    if (selectedRow < 0) return;

    // Tablo hücrelerinden güvenli okuma
    String dersKodu = String.valueOf(jTable1.getValueAt(selectedRow, 0));
    String dersAdi  = String.valueOf(jTable1.getValueAt(selectedRow, 1));

    // Aktif şemayı belirle (computer/software/...)
    String schema = DbUtil.schemaForDepartment(currentUserDepartment);

    // Tam nitelikli tablo adlarıyla (şemayı yazarak) sorgu
    final String sql =
        "SELECT DISTINCT s.ogrenci_no, s.ad_soyad " +
        "FROM " + schema + ".students s " +
        "JOIN " + schema + ".ogrenci_ders od ON s.ogrenci_no = od.ogrenci_no " +
        "WHERE od.ders_kodu = ? " +
        "ORDER BY s.ogrenci_no";

    StringBuilder ogrenciOutput = new StringBuilder("Dersi Alan Öğrenciler:\n");

    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment);
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        // İstersen debug:
        // DbUtil.logSearchPath(conn);  // "computer, public" gibi

        pstmt.setString(1, dersKodu);

        boolean found = false;
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                found = true;
                String no      = rs.getString("ogrenci_no");
                String adSoyad = rs.getString("ad_soyad");
                ogrenciOutput.append(no).append(" – ").append(adSoyad).append('\n');
            }
        }

        if (!found) {
            ogrenciOutput.setLength(0);
            ogrenciOutput.append("Bu dersi alan öğrenci bulunmamaktadır.");
        }

        // Metni hazırla
        String tamSonucMetni =
            "Seçilen Ders: " + (dersAdi == null ? "" : dersAdi) +
            " (" + dersKodu + ")\n\n" + ogrenciOutput;

        // Göster
        JTextArea textArea = new JTextArea(tamSonucMetni);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(450, 400));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Ders Detayları ve Öğrenciler",
            JOptionPane.INFORMATION_MESSAGE
        );

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Öğrenci listesi çekilirken hata: " + e.getMessage(),
            "Hata",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
   

    private void jTextField8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField8ActionPerformed

    private void loadDersListesi(javax.swing.JTable jTable) {
    // 1) JTable modeli (hücreler düzenlenemez)
    DefaultTableModel model = new DefaultTableModel(
        new Object[]{"DERS KODU", "DERS ADI"}, 0
    ) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    jTable.setModel(model);

    // 2) ŞEMA AYARLI bağlantı (login'den gelen currentUserDepartment alanı)
    final String sql = "SELECT ders_kodu, ders_adi FROM dersler ORDER BY ders_kodu";

    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment);
         PreparedStatement pstmt = conn.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {

        // (Opsiyonel) hangi şemadayız gör:
        // DbUtil.logSearchPath(conn); // "software, public" gibi

        // 3) Sonuçları tabloya ekle
        while (rs.next()) {
            String dersKodu = rs.getString("ders_kodu");
            String dersAdi  = rs.getString("ders_adi");
            model.addRow(new Object[]{dersKodu, dersAdi});
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Ders listesi yüklenirken veritabanı hatası: " + e.getMessage(),
            "Hata",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
    
    private void loadDerslikler(javax.swing.JTable jTable) {
 
    // 1) JTable modeli
    DefaultTableModel model = new DefaultTableModel(
        new Object[]{"SINIF ID", "SINIF ADI","ENINE","BOYUNA","SIRA YAPISI","GÖSTER"}, 0
    ) {
        @Override public boolean isCellEditable(int row, int column) {
            if (column == 5) {
                // Seçili satırdan görselleştirme için değerleri çek
                Object vEn  = jTable.getModel().getValueAt(row, 2);
                Object vBoy = jTable.getModel().getValueAt(row, 3);
                Object vYap = jTable.getModel().getValueAt(row, 4);
                Object vAdi = jTable.getModel().getValueAt(row, 1);

                // Güvenli parse
                en   = Integer.parseInt(String.valueOf(vEn));
                boy  = Integer.parseInt(String.valueOf(vBoy));
                yapi = Integer.parseInt(String.valueOf(vYap));
                sinifadi = String.valueOf(vAdi);

                ClassVisualization st = new ClassVisualization();
                st.setVisible(true);
                return false;
            }
            return false; // hücreleri düzenlenemez yapıyoruz
        }
    };
    jTable.setModel(model);

    // 2) ŞEMA AYARLI BAĞLANTI (login'den gelen currentUserDepartment alanını kullan)
    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment);
         PreparedStatement pstmt = conn.prepareStatement(
             "SELECT sinif_id, sinif_adi, enine_sira, boyuna_sira, sira_yapisi " +
             "FROM classrooms ORDER BY sinif_id"
         );
         ResultSet rs = pstmt.executeQuery()) {

        // 3) Sonuçları tabloya bas
        while (rs.next()) {
            String sinifId    = String.valueOf(rs.getInt("sinif_id"));
            String sinifAdi   = rs.getString("sinif_adi");
            String enineSira  = String.valueOf(rs.getInt("enine_sira"));
            String boyunaSira = String.valueOf(rs.getInt("boyuna_sira"));
            String siraYapisi = String.valueOf(rs.getInt("sira_yapisi"));
            String goster     = "Göster";

            model.addRow(new Object[]{sinifId, sinifAdi, enineSira, boyunaSira, siraYapisi, goster});
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Derslik listesi yüklenirken hata: " + e.getMessage(),
            "Hata",
            JOptionPane.ERROR_MESSAGE
        );
    }}
    
   
// jTableDersSecimi sütun indexleri (soldan sağa)
private static final int COL_INCLUDE   = 0; // "Dahil Et" (checkbox)
private static final int COL_CODE      = 1; // "Ders Kodu"
private static final int COL_NAME      = 2; // "Ders Adı"
private static final int COL_DURATION  = 3; // "Sınav Süresi (dk)"
private static final int COL_SAME_SLOT = 4; // "Aynı Anda" (checkbox)

// 1) jTableDersSecimi -> <schema>.courses
private void saveCoursesFromTable(Connection c, javax.swing.JTable table, String coursesTable) throws SQLException {
    javax.swing.table.TableModel m = table.getModel();

    // UNIQUE gerektirmeyen güvenli UPSERT:
    final String SQL_UPDATE =
        "UPDATE " + coursesTable + " " +
        "SET include=?, name=?, duration_min=?, same_slot=? " +
        "WHERE code=?";

    final String SQL_INSERT =
        "INSERT INTO " + coursesTable + " (include, code, name, duration_min, same_slot) " +
        "VALUES (?,?,?,?,?)";

    try (PreparedStatement psUpd = c.prepareStatement(SQL_UPDATE);
         PreparedStatement psIns = c.prepareStatement(SQL_INSERT)) {

        for (int r = 0; r < m.getRowCount(); r++) {
            Object oInc  = m.getValueAt(r, COL_INCLUDE);
            Object oCode = m.getValueAt(r, COL_CODE);
            Object oName = m.getValueAt(r, COL_NAME);
            Object oDur  = m.getValueAt(r, COL_DURATION);
            Object oSame = m.getValueAt(r, COL_SAME_SLOT);

            if (oCode == null || oName == null) continue;

            boolean include = toBool(oInc);
            String  code    = String.valueOf(oCode).trim();
            String  name    = String.valueOf(oName).trim();
            int     dur     = parseIntSafe(oDur, 75);
            boolean same    = toBool(oSame);

            // 1) UPDATE dene
            psUpd.setBoolean(1, include);
            psUpd.setString (2, name);
            psUpd.setInt    (3, dur);
            psUpd.setBoolean(4, same);
            psUpd.setString (5, code);
            int affected = psUpd.executeUpdate();

            // 2) Yoksa INSERT
            if (affected == 0) {
                psIns.setBoolean(1, include);
                psIns.setString (2, code);
                psIns.setString (3, name);
                psIns.setInt    (4, dur);
                psIns.setBoolean(5, same);
                psIns.addBatch();
            }
        }

        psIns.executeBatch();
    }
}

// 2) Meta -> <schema>.exam_plan_meta (DATE alanları!)
private void saveExamMetaDateOnly(Connection c,
                                  javax.swing.JComboBox<?> examTypeCombo,
                                  javax.swing.JTextField bufferText,
                                  com.toedter.calendar.JDateChooser startChooser,
                                  com.toedter.calendar.JDateChooser endChooser,
                                  String metaTable) throws SQLException {

    String examType = String.valueOf(examTypeCombo.getSelectedItem());
    int bufferMin   = parseIntSafe(bufferText.getText(), 15);

    java.time.LocalDate start = toLocalDate((java.util.Date) startChooser.getDate());
    java.time.LocalDate end   = toLocalDate((java.util.Date) endChooser.getDate());
    if (start == null || end == null) throw new IllegalArgumentException("Tarih(ler) boş olamaz.");
    if (start.isAfter(end)) throw new IllegalArgumentException("Başlangıç tarihi bitişten büyük olamaz.");

    final String sql = "INSERT INTO " + metaTable +
            " (exam_type, buffer_min, start_datetime, end_datetime) VALUES (?,?,?,?)";

    try (PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, examType);
        ps.setInt   (2, bufferMin);
        ps.setDate  (3, java.sql.Date.valueOf(start)); // DATE
        ps.setDate  (4, java.sql.Date.valueOf(end));   // DATE
        ps.executeUpdate();
    }
}

// ---- basit yardımcılar ----
private static boolean toBool(Object v) {
    if (v == null) return false;
    if (v instanceof Boolean b) return b;
    String s = v.toString().trim().toLowerCase();
    return s.equals("true") || s.equals("1") || s.equals("yes") || s.equals("evet");
}
private static int parseIntSafe(Object v, int def) {
    if (v == null) return def;
    try { return Integer.parseInt(v.toString().trim()); } catch (Exception e) { return def; }
}
private static java.time.LocalDate toLocalDate(java.util.Date d) {
    if (d == null) return null;
    return d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
}
    
    public Map<String, String> getAllDersler() {
    // Sıralı kalsın
    Map<String, String> dersListesi = new LinkedHashMap<>();

    // Aktif şema (login’e göre)
    String schema = DbUtil.schemaForDepartment(currentUserDepartment);

    // 1) Eski tablo: <schema>.dersler  (ders_kodu / ders_adi)
    final String sqlTryDersler =
        "SELECT ders_kodu AS code, ders_adi AS name " +
        "FROM " + schema + ".dersler " +
        "ORDER BY ders_kodu";

    // 2) Yeni tablo: <schema>.courses (code / name)
    final String sqlFallbackCourses =
        "SELECT code, name " +
        "FROM " + schema + ".courses " +
        "ORDER BY code";

    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {
        // DbUtil.logSearchPath(conn); // debug için açabilirsin

        // Önce dersler tablosunu dene
        try (PreparedStatement ps = conn.prepareStatement(sqlTryDersler);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dersListesi.put(rs.getString("code"), rs.getString("name"));
            }
            return dersListesi; // başarılıysa direkt dön

        } catch (SQLException ignore) {
            // dersler yoksa / erişilemiyorsa courses’a düş
            try (PreparedStatement ps2 = conn.prepareStatement(sqlFallbackCourses);
                 ResultSet rs2 = ps2.executeQuery()) {

                while (rs2.next()) {
                    dersListesi.put(rs2.getString("code"), rs2.getString("name"));
                }
                return dersListesi;
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Ders listesi okunamadı: " + e.getMessage(),
            "Veritabanı Hatası",
            JOptionPane.ERROR_MESSAGE
        );
        return dersListesi;
    }
}

    private int getDersSuresiInput() {
    // Varsayılan değer olarak 75 dk önerelim
    String input = (String) JOptionPane.showInputDialog(
        null, 
        "Lütfen sınavlar için geçerli olacak varsayılan süreyi (dakika) girin:", 
        "Sınav Süresi Girişi", 
        JOptionPane.QUESTION_MESSAGE, 
        null, 
        null, 
        "75" // Başlangıç değeri
    );

    // Eğer kullanıcı 'İptal' veya kapat düğmesine basarsa
    if (input == null) {
        return -1; // -1 döndürerek işlemi iptal edebiliriz
    }

    try {
        int sure = Integer.parseInt(input.trim());
        if (sure <= 0) {
            JOptionPane.showMessageDialog(null, "Süre 0'dan büyük bir sayı olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
            return getDersSuresiInput(); // Geçersiz giriş, tekrar dene
        }
        return sure;
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Lütfen sadece sayısal bir değer girin.", "Hata", JOptionPane.ERROR_MESSAGE);
        return getDersSuresiInput(); // Geçersiz giriş, tekrar dene
    }
}
    
  private void fillDersSecimiTable(javax.swing.JTable jTableDersSecimi, int defaultDuration) {
    Map<String, String> dersler = getAllDersler();
    
    DefaultTableModel model = new DefaultTableModel(
        // YENİ SÜTUN EKLENDİ: "ÖZEL SINAV"
        new Object[]{"DAHİL ET", "DERS KODU", "DERS ADI", "SINAV SURESI (dk)", "AYNI ANDA BAŞKA SINAV OLMAMASI"}, 0
    ) {
        // DÜZENLENEBİLİRLİK KONTROLÜ
        @Override
        public boolean isCellEditable(int row, int column) {
            // 0 (DAHİL ET), 3 (SINAV SÜRESİ) ve 4 (ÖZEL SINAV) düzenlenebilir olmalı.
            return column == 0 || column == 3 || column == 4; 
        }
        
        // SÜTUN TİPLERİ KONTROLÜ
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0 || columnIndex == 4) return Boolean.class; // Checkbox için
            if (columnIndex == 3) return Integer.class; // Süre için
            return super.getColumnClass(columnIndex);
        }
    };
    
    jTableDersSecimi.setModel(model);
    
    // Tüm dersleri varsayılan olarak programa dahil etmek için true (işaretli) ekle
    for (Map.Entry<String, String> entry : dersler.entrySet()) {
        model.addRow(new Object[]{
            Boolean.TRUE,        // 0. Sütun: DAHİL ET
            entry.getKey(),      // 1. Sütun: DERS KODU
            entry.getValue(),    // 2. Sütun: DERS ADI
            defaultDuration,     // 3. Sütun: SINAV SÜRESİ (Pop-up'tan gelen değer)
            Boolean.FALSE        // 4. Sütun: ÖZEL SINAV (Varsayılan: İşaretli Değil)
        });
    }
}

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
    // 1) Girdi
    String ogrenciNo = jTextField8.getText().trim();
    if (ogrenciNo.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Lütfen öğrenci numarası girin.", "Uyarı",
                                      JOptionPane.WARNING_MESSAGE);
        return;
    }

    // 2) Şema adı ve şema ayarlı bağlantı
    String schema = DbUtil.schemaForDepartment(currentUserDepartment);

    String sql =
        "SELECT DISTINCT s.ad_soyad, d.ders_adi, od.ders_kodu " +
        "FROM " + schema + ".students s " +
        "JOIN " + schema + ".ogrenci_ders od ON s.ogrenci_no = od.ogrenci_no " +
        "LEFT JOIN " + schema + ".dersler d ON od.ders_kodu = d.ders_kodu " +
        "WHERE s.ogrenci_no = ? " +
        "ORDER BY od.ders_kodu";

    String ogrenciAdSoyad = null;
    StringBuilder derslerOutput = new StringBuilder();

    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment);
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        // DbUtil.logSearchPath(conn); // istersen bak: "computer, public" gibi

        pstmt.setString(1, ogrenciNo);

        try (ResultSet rs = pstmt.executeQuery()) {
            boolean recordFound = false;
            while (rs.next()) {
                recordFound = true;

                if (ogrenciAdSoyad == null) {
                    ogrenciAdSoyad = rs.getString("ad_soyad");
                }

                String dersAdi  = rs.getString("ders_adi");
                String dersKodu = rs.getString("ders_kodu");
                if (dersAdi == null || dersAdi.isBlank()) {
                    dersAdi = "(Ders Adı Bulunamadı)";
                }

                derslerOutput.append("- ")
                             .append(dersAdi)
                             .append(" (Kodu: ").append(dersKodu).append(")\n");
            }

            if (recordFound) {
                String sonucMetni =
                    "Öğrenci No: " + ogrenciNo +
                    "\nÖğrenci Adı: " + ogrenciAdSoyad +
                    "\n\nAldığı Tüm Dersler:\n" + derslerOutput;

                JTextArea textArea = new JTextArea(sonucMetni);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);

                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new java.awt.Dimension(420, 320));

                JOptionPane.showMessageDialog(this, scrollPane,
                        "Öğrenci Detayları: " + ogrenciNo, JOptionPane.INFORMATION_MESSAGE);

            } else {
                JOptionPane.showMessageDialog(this,
                    ogrenciNo + " numaralı öğrenci veya ders kaydı bulunamadı.",
                    "Sonuç Bulunamadı", JOptionPane.INFORMATION_MESSAGE);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Veritabanı Hatası: " + e.getMessage(),
            "Hata", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_jButton14ActionPerformed

    
    
    
    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
   try {
       String examType = String.valueOf(jComboBox1.getSelectedItem());
        // 1) Takvimden seçilen günleri al
        java.util.Set<java.util.Date> selectedDatesSet = jXMonthView1.getSelection();
        if (selectedDatesSet.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Hiç tarih seçilmedi.");
            return; // işlem yapılmasın
        }

        // Seçilen günleri List<LocalDate> ve sırala
        java.util.List<java.time.LocalDate> selectedDays = selectedDatesSet.stream()
                .map(d -> d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate())
                .sorted()
                .toList();

        // 2) DB ve tablo işlemleri (courses + meta)
        try (java.sql.Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {

            final String schema      = DbUtil.schemaForDepartment(currentUserDepartment);
            final String TBL_COURSES = schema + ".courses";
            final String TBL_META    = schema + ".exam_plan_meta";
            final String durationCol = resolveDurationCol(conn, schema);

            // Tabloları oluştur (aynı önceki kod)
            try (java.sql.Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS " + TBL_COURSES + " (id bigserial PRIMARY KEY)");
                st.executeUpdate("ALTER TABLE " + TBL_COURSES + " ADD COLUMN IF NOT EXISTS include boolean NOT NULL DEFAULT true");
                st.executeUpdate("ALTER TABLE " + TBL_COURSES + " ADD COLUMN IF NOT EXISTS code text NOT NULL DEFAULT ''");
                st.executeUpdate("ALTER TABLE " + TBL_COURSES + " ADD COLUMN IF NOT EXISTS name text NOT NULL DEFAULT ''");
                if (durationCol.equals("duration_min")) {
                    st.executeUpdate("ALTER TABLE " + TBL_COURSES + " ADD COLUMN IF NOT EXISTS duration_min integer NOT NULL DEFAULT 75");
                } else {
                    st.executeUpdate("ALTER TABLE " + TBL_COURSES + " ADD COLUMN IF NOT EXISTS duration_time integer NOT NULL DEFAULT 75");
                }
                st.executeUpdate("ALTER TABLE " + TBL_COURSES + " ADD COLUMN IF NOT EXISTS same_slot boolean NOT NULL DEFAULT false");

                st.executeUpdate("CREATE TABLE IF NOT EXISTS " + TBL_META + " (" +
                        "id bigserial PRIMARY KEY," +
                        "exam_type text NOT NULL," +
                        "buffer_min integer NOT NULL DEFAULT 15," +
                        "start_datetime date NOT NULL," +
                        "end_datetime date NOT NULL," +
                        "created_at timestamp NOT NULL DEFAULT now()" +
                        ")");
            }

            // Transaction: courses + meta
            boolean oldAuto = conn.getAutoCommit();
            try {
                conn.setAutoCommit(false);

                // courses güncelle/ekle (aynı önceki kod)
                final String SQL_UPD = "UPDATE " + TBL_COURSES + " SET include=?, name=?," + durationCol + "=?, same_slot=? WHERE code=?";
                final String SQL_INS = "INSERT INTO " + TBL_COURSES + " (include, code, name, " + durationCol + ", same_slot) VALUES (?,?,?,?,?)";

                try (java.sql.PreparedStatement psUpd = conn.prepareStatement(SQL_UPD);
                     java.sql.PreparedStatement psIns = conn.prepareStatement(SQL_INS)) {

                    javax.swing.table.TableModel m = jTableDersSecimi.getModel();
                    for (int r = 0; r < m.getRowCount(); r++) {
                        Object oInc  = m.getValueAt(r, 0);
                        Object oCode = m.getValueAt(r, 1);
                        Object oName = m.getValueAt(r, 2);
                        Object oDur  = m.getValueAt(r, 3);
                        Object oSame = m.getValueAt(r, 4);
                        if (oCode == null || oName == null) continue;

                        boolean include = (oInc instanceof Boolean) ? (Boolean) oInc
                                : String.valueOf(oInc).trim().equalsIgnoreCase("true");
                        String  code    = String.valueOf(oCode).trim();
                        String  name    = String.valueOf(oName).trim();
                        int     dur;
                        try { dur = Integer.parseInt(String.valueOf(oDur).trim()); } catch (Exception e) { dur = 75; }
                        boolean same = (oSame instanceof Boolean) ? (Boolean) oSame
                                : String.valueOf(oSame).trim().equalsIgnoreCase("true");

                        psUpd.setBoolean(1, include);
                        psUpd.setString (2, name);
                        psUpd.setInt    (3, dur);
                        psUpd.setBoolean(4, same);
                        psUpd.setString (5, code);
                        int affected = psUpd.executeUpdate();

                        if (affected == 0) {
                            psIns.setBoolean(1, include);
                            psIns.setString (2, code);
                            psIns.setString (3, name);
                            psIns.setInt    (4, dur);
                            psIns.setBoolean(5, same);
                            psIns.addBatch();
                        }
                    }
                    psIns.executeBatch();
                }

                // exam_plan_meta yaz
                java.time.LocalDate start = selectedDays.get(0);
                java.time.LocalDate end   = selectedDays.get(selectedDays.size() - 1);
                
                int bufferMin;
                try { bufferMin = Integer.parseInt(jTextField5.getText().trim()); } catch (Exception e) { bufferMin = 15; }

                try (java.sql.PreparedStatement ps =
                             conn.prepareStatement("INSERT INTO " + TBL_META + " (exam_type, buffer_min, start_datetime, end_datetime) VALUES (?,?,?,?)")) {
                    ps.setString(1, examType);
                    ps.setInt(2, bufferMin);
                    ps.setDate(3, java.sql.Date.valueOf(start));
                    ps.setDate(4, java.sql.Date.valueOf(end));
                    ps.executeUpdate();
                }

                conn.commit();
                try { conn.setAutoCommit(oldAuto); } catch (Exception ignore) {}
            } catch (Exception writeEx) {
                try { conn.rollback(); } catch (Exception ignore) {}
                try { conn.setAutoCommit(true); } catch (Exception ignore) {}
                throw writeEx;
            }

            // 3) Derslikleri ve öğrencileri al
            java.util.List<ExamSchedulerPg.Classroom> classrooms = ExamSchedulerPg.fetchClassrooms(conn);
            if (classrooms.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Derslik yok!");
                return;
            }

            // 4) Programı oluştur + Excel (sınıf ve kapasiteye göre)
            java.io.File baseDir = new java.io.File(System.getProperty("user.dir"), "SınavProgramları");
            if (!baseDir.exists()) baseDir.mkdirs();

            java.util.Locale tr = new java.util.Locale("tr", "TR");
            String deptRaw = (currentUserDepartment == null ? "bolum" : currentUserDepartment.trim());
            String deptPretty = deptRaw.isEmpty() ? "Bölüm" : deptRaw.substring(0,1).toUpperCase(tr) + deptRaw.substring(1).toLowerCase(tr);

            String fileName = (deptPretty + " - " + examType + " Takvimi").replaceAll("[\\\\/:*?\"<>|]+", "-") + ".xlsx";
            java.io.File outFile = new java.io.File(baseDir, fileName);
            if (outFile.exists()) {
                String ts = new java.text.SimpleDateFormat("yyyyMMdd_HHmm").format(new java.util.Date());
                outFile = new java.io.File(baseDir, (deptPretty + " - " + examType + " Takvimi (" + ts + ")").replaceAll("[\\\\/:*?\"<>|]+", "-") + ".xlsx");
            }

            ExamSchedulerPg.Result r = ExamSchedulerPg.scheduleAndExportWithConn(
                    conn,
                    selectedDays,
                    classrooms,       // artık derslik bilgisi de gönderiliyor
                    true,
                    java.time.LocalTime.of(9,0),
                    outFile.getAbsolutePath()
            );

            javax.swing.JOptionPane.showMessageDialog(this,
                    "Program oluşturuldu.\nToplam ders: " + r.totalCourses() +
                            "\nPlanlanan: " + r.scheduled() +
                            "\nExcel: " + r.outputPath()
            );

        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Hata: " + ex.getMessage(),
                    "Hata",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this,
                "Hata: " + ex.getMessage(),
                "Hata",
                javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }
   
   jPanel17.setVisible(true);
   jButton15.setVisible(true);
  
       }//GEN-LAST:event_jButton4ActionPerformed
    
    
  
private String resolveDurationCol(java.sql.Connection conn, String schema) throws java.sql.SQLException {
    final String sql = """
        SELECT column_name
        FROM information_schema.columns
        WHERE table_schema = ? AND table_name = 'courses'
          AND column_name IN ('duration_min','duration_time')
        ORDER BY CASE column_name WHEN 'duration_min' THEN 1 ELSE 2 END
        LIMIT 1
    """;
    try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, schema);
        try (java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getString(1);
        }
    }
    // Hiçbiri yoksa ekle ve onu kullan
    try (java.sql.Statement st = conn.createStatement()) {
        st.executeUpdate("ALTER TABLE " + schema + ".courses ADD COLUMN IF NOT EXISTS duration_min integer NOT NULL DEFAULT 75");
    }
    return "duration_min";
}
    
    
    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
    // 1) Alanları oku
    String derslikAdi  = jTextField2.getText().trim();
    String derslikKodu = jTextField1.getText().trim();
    String kapasite    = jTextField4.getText().trim();
    String enineSira   = jTextField6.getText().trim();
    String boyunaSira  = jTextField10.getText().trim();
    String siraYapisi  = jTextField9.getText().trim();

    // 2) Basit kontroller
    if (derslikAdi.isEmpty())  { jLabel26.setText("Sınıf adı boş olamaz."); return; }
    if (derslikKodu.isEmpty()) { jLabel26.setText("Sınıf kodu boş olamaz."); return; }
    if (kapasite.isEmpty())    { jLabel26.setText("Kapasite boş olamaz."); return; }
    if (enineSira.isEmpty())   { jLabel26.setText("Enine sıra boş olamaz."); return; }
    if (boyunaSira.isEmpty())  { jLabel26.setText("Boyuna sıra boş olamaz."); return; }
    if (siraYapisi.isEmpty())  { jLabel26.setText("Sıra yapısı boş olamaz."); return; }

    int sinifId, kap, enSir, boySir, sirYap;
    try {
        sinifId = Integer.parseInt(derslikKodu);
        kap     = Integer.parseInt(kapasite);
        enSir   = Integer.parseInt(enineSira);
        boySir  = Integer.parseInt(boyunaSira);
        sirYap  = Integer.parseInt(siraYapisi);
    } catch (NumberFormatException nfe) {
        jLabel26.setText("Sayısal alanlara geçerli değer giriniz.");
        return;
    }

    // 3) Şema ayarlı bağlantı (girişten gelen currentUserDepartment alanını kullanıyoruz)
    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {
        DbUtil.logSearchPath(conn); // debug: "software, public" / "computer, public" vs.

        // -- Sadece INSERT:
        // final String sql = "INSERT INTO classrooms (sinif_adi, sinif_id, kapasite, enine_sira, boyuna_sira, sira_yapisi) VALUES (?,?,?,?,?,?)";

        // -- Önerilen: UPSERT (sinif_id veya sinif_adi üzerinde UNIQUE varsa çakışanda günceller)
        final String sql = """
            INSERT INTO classrooms (sinif_adi, sinif_id, kapasite, enine_sira, boyuna_sira, sira_yapisi)
            VALUES (?,?,?,?,?,?)
            ON CONFLICT (sinif_id) DO UPDATE SET
              sinif_adi  = EXCLUDED.sinif_adi,
              kapasite   = EXCLUDED.kapasite,
              enine_sira = EXCLUDED.enine_sira,
              boyuna_sira= EXCLUDED.boyuna_sira,
              sira_yapisi= EXCLUDED.sira_yapisi
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, derslikAdi);
            ps.setInt(2, sinifId);
            ps.setInt(3, kap);
            ps.setInt(4, enSir);
            ps.setInt(5, boySir);
            ps.setInt(6, sirYap);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                jLabel26.setText("Derslik kaydı başarıyla işlendi.");
                jLabel26.setForeground(new Color(60, 200, 60));
            } else {
                jLabel26.setText("Kayıt yapılamadı.");
                jLabel26.setForeground(new Color(225, 53, 50));
            }
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Veritabanı hatası: " + ex.getMessage(),
                                      "Hata", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jTextField12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField12ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField12ActionPerformed

    private void jButton16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton16ActionPerformed
                                          
        
     String sinifIdText = jTextField12.getText().trim();
        int sinif_id;
        
        // 1. Giriş Doğrulama ve Parçalama
        if (sinifIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen bir Sınıf ID'si girin.", "Hata", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            sinif_id = Integer.parseInt(sinifIdText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Sınıf ID'si sadece sayısal bir değer olmalıdır.", "Hatalı Giriş", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Veritabanı işlemleri için gerekli değişkenler
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        String SQL_QUERY = "SELECT sinif_id, sinif_adi, enine_sira, boyuna_sira, sira_yapisi FROM classrooms WHERE sinif_id = ?"; 
        
        try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {
            
            pst = conn.prepareStatement(SQL_QUERY);
            pst.setInt(1, sinif_id);
            rs = pst.executeQuery();

            // =========================================================================
            // 2. JTable2 için özel DefaultTableModel oluşturma ve GÖSTER/SİL işlevlerini ekleme
            // 'model' değişkeni artık final olmak zorunda değil.
            // =========================================================================
            DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "ADI", "ENINE", "BOYUNA", "YAPISI", "GÖSTER", "SİL"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    
                    if (column == 5) {
                        // GÖSTER İşlevi
                        try {
                            // ... Görselleştirme mantığı (burada değişiklik yok)
                            Object vEn  = jTable2.getModel().getValueAt(row, 2); 
                            Object vBoy = jTable2.getModel().getValueAt(row, 3);
                            Object vYap = jTable2.getModel().getValueAt(row, 4);
                            Object vAdi = jTable2.getModel().getValueAt(row, 1);

                            en       = Integer.parseInt(String.valueOf(vEn));
                            boy      = Integer.parseInt(String.valueOf(vBoy));
                            yapi     = Integer.parseInt(String.valueOf(vYap));
                            sinifadi = String.valueOf(vAdi);

                            ClassVisualization st = new ClassVisualization();
                            st.setVisible(true);

                        } catch (Exception visualizationEx) {
                            JOptionPane.showMessageDialog(jTable2.getRootPane(), "Görselleştirme verisi hatalı: " + visualizationEx.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                        }
                        return false; 
                    
                    } else if (column == 6) {
                        // SİL İşlevi
                        
                        int confirm = JOptionPane.showConfirmDialog(jTable2.getRootPane(), "Bu sınıfı (" + jTable2.getModel().getValueAt(row, 1) + ") silmek istediğinizden emin misiniz?", "Silme Onayı", JOptionPane.YES_NO_OPTION);
                        
                        if (confirm == JOptionPane.YES_OPTION) {
                            Object vId = jTable2.getModel().getValueAt(row, 0);
                            int idToSil;
                            try {
                                idToSil = Integer.parseInt(String.valueOf(vId));
                            } catch (NumberFormatException e) {
                                JOptionPane.showMessageDialog(jTable2.getRootPane(), "Sınıf ID'si hatalı.", "Hata", JOptionPane.ERROR_MESSAGE);
                                return false;
                            }
                            
                            // Silme işlemini gerçekleştir
                            if (deleteClassroom(idToSil)) {
                                // Hata çıkaran kısmı JTable'ın güncel modelini alarak değiştiriyoruz:
                                DefaultTableModel currentModel = (DefaultTableModel) jTable2.getModel();
                                currentModel.removeRow(row); 
                                
                                JOptionPane.showMessageDialog(jTable2.getRootPane(), "Sınıf başarıyla silindi.", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(jTable2.getRootPane(), "Sınıf silinirken bir hata oluştu.", "Hata", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                        return false; 
                    }

                    return true; 
                }
            };
            
            jTable2.setModel(model);
            // =========================================================================
            
            // 3. Sonuçları tabloya bas
            boolean found = false;
            while (rs.next()) {
                String sinifId      = String.valueOf(rs.getInt("sinif_id"));
                String sinifAdi     = rs.getString("sinif_adi");
                String enineSira    = String.valueOf(rs.getInt("enine_sira"));
                String boyunaSira   = String.valueOf(rs.getInt("boyuna_sira"));
                String siraYapisi   = String.valueOf(rs.getInt("sira_yapisi"));
                
                String goster       = "Göster";
                String sil          = "Sil"; 
                
                model.addRow(new Object[]{sinifId, sinifAdi, enineSira, boyunaSira, siraYapisi, goster, sil});
                found = true;
            }
            
            if (!found) {
                JOptionPane.showMessageDialog(this, "Belirtilen ID (" + sinif_id + ") ile eşleşen bir sınıf bulunamadı.", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
                jTable2.setModel(new DefaultTableModel());
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Veritabanı hatası oluştu: " + ex.getMessage(), "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sistem hatası oluştu: " + ex.getMessage(), "Sistem Hatası", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }//GEN-LAST:event_jButton16ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
       // 1. Tablo Modelini Al
        // Güncel verilerin JTable'dan alınması gerekir.
        TableModel tableModel = jTable2.getModel();

        // 2. Tabloda veri olup olmadığını kontrol et
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Güncellenecek sınıf bilgisi bulunamadı.", "Hata", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Tablonun ilk (ve beklenen tek) satırındaki değerleri al
        try {
            // Tablo Kolonları: {"ID"(0), "ADI"(1), "ENINE"(2), "BOYUNA"(3), "YAPISI"(4), "GÖSTER", "SİL"}

            // 3. Değerleri Çekme ve Tür Dönüşümü (String'den int/String)
            // .toString().trim() ile güvenli String'e dönüştürme ve boşlukları temizleme
            int sinifId = Integer.parseInt(tableModel.getValueAt(0, 0).toString().trim());
            String sinifAdi = tableModel.getValueAt(0, 1).toString().trim();
            int enineSira = Integer.parseInt(tableModel.getValueAt(0, 2).toString().trim());
            int boyunaSira = Integer.parseInt(tableModel.getValueAt(0, 3).toString().trim());
            int siraYapisi = Integer.parseInt(tableModel.getValueAt(0, 4).toString().trim());

            // 4. SQL UPDATE Sorgusu
            // sinif_id'yi WHERE koşulunda kullanıyoruz.
            String SQL_UPDATE = "UPDATE classrooms SET sinif_adi = ?, enine_sira = ?, boyuna_sira = ?, sira_yapisi = ? WHERE sinif_id = ?";

            // 5. Veritabanı Bağlantısı ve Güncelleme İşlemi
            try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment);
                 PreparedStatement pstmt = conn.prepareStatement(SQL_UPDATE)) {

                // Parametreleri ayarla
                pstmt.setString(1, sinifAdi);
                pstmt.setInt(2, enineSira);
                pstmt.setInt(3, boyunaSira);
                pstmt.setInt(4, siraYapisi);
                pstmt.setInt(5, sinifId); // WHERE koşulu (ID)

                // Sorguyu çalıştır
                int affectedRows = pstmt.executeUpdate();

                // 6. Geri Bildirim
                if (affectedRows > 0) {
                    JOptionPane.showMessageDialog(this, "Sınıf bilgileri başarıyla güncellendi (ID: " + sinifId + ")", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Güncelleme başarısız oldu. Sınıf ID (" + sinifId + ") bulunamadı.", "Hata", JOptionPane.ERROR_MESSAGE);
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Veritabanı hatası oluştu: " + ex.getMessage(), "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }

        } catch (NumberFormatException ex) {
            // Sayısal alanlara (ID, ENINE, BOYUNA, YAPISI) hatalı veri girilmesi
            JOptionPane.showMessageDialog(this, "Hatalı sayısal veri girişi! Lütfen ID, ENINE, BOYUNA ve YAPISI alanlarını kontrol edin.", "Hata", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            // Diğer olası hatalar (Bağlantı hatası, vb.)
            JOptionPane.showMessageDialog(this, "Sistem hatası oluştu: " + ex.getMessage(), "Sistem Hatası", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jComboBoxExamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxExamActionPerformed
    String selectedExamCode = (String) jComboBoxExam.getSelectedItem();
    jComboBoxClassroom.removeAllItems();
    currentPlacementMap = null; // Yeni sınav seçildiğinde yerleşim haritasını temizle
    
    if (selectedExamCode == null || selectedExamCode.isEmpty() || scheduledExamsByCode == null) return;

    List<ExamSchedulerPg.Scheduled> scheduledList = scheduledExamsByCode.get(selectedExamCode);
    if (scheduledList == null) return;
    
    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {
        
        // 1. Tüm öğrencileri ve tüm derslikleri çek
        List<String> allStudents = ExamSchedulerPg.fetchStudentsForCourse(conn, selectedExamCode);
        List<ExamSchedulerPg.Classroom> allClassrooms = ExamSchedulerPg.fetchClassrooms(conn);
        
        // 2. Sınava atanmış dersliklerin sıralı listesini oluştur
        List<String> scheduledRoomNames = scheduledList.stream()
                                                    .flatMap(s -> s.classrooms().stream())
                                                    .distinct()
                                                    .sorted() // Derslikleri isme göre sıralı yerleştirmek için
                                                    .collect(java.util.stream.Collectors.toList());
        
        // 3. Yerleşim haritasını hesapla ve kaydet
        currentPlacementMap = calculatePlacement(allStudents, scheduledRoomNames, allClassrooms);
        
        // 4. JComboBoxClassroom'u doldur (yerleşim haritasındaki dersliklerle)
        currentPlacementMap.keySet().stream()
                           .sorted()
                           .forEach(jComboBoxClassroom::addItem);

    } catch (Exception ex) {
        ex.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Yerleşim hesaplanırken hata oluştu: " + ex.getMessage(), 
            "Hata", javax.swing.JOptionPane.ERROR_MESSAGE);
    }

    // Görseli temizle
    if (seatingPanel != null) {
        seatingPanel.setSeatingData(null, 0,0,0,0);
    }
    }//GEN-LAST:event_jComboBoxExamActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
    String selectedClassroomName = (String) jComboBoxClassroom.getSelectedItem();
    
    if (selectedClassroomName == null || currentPlacementMap == null || seatingPanel == null) {
        // Uyarı, derslik seçimi veya veri yükleme (placement map) eksikse
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Lütfen bir derslik seçin veya sınav verilerinin yüklendiğinden emin olun.", 
            "Uyarı", javax.swing.JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    ClassroomPlacement placement = currentPlacementMap.get(selectedClassroomName);
    
    if (placement == null) {
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Seçilen derslik için yerleşim bilgisi bulunamadı.", 
            "Hata", javax.swing.JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {
        
        
        
        // 1. Seçilen dersliğin kapasitesini bul (görselleştirme ızgarası için)
        List<ExamSchedulerPg.Classroom> allRooms = ExamSchedulerPg.fetchClassrooms(conn);
        int capacity = allRooms.stream()
                               .filter(c -> c.name().equals(selectedClassroomName))
                               .mapToInt(ExamSchedulerPg.Classroom::capacity)
                               .findFirst()
                               .orElse(0);
   
        
        ExamSchedulerPg.Classroom selectedRoom = allRooms.stream()
                               .filter(c -> c.name().equals(selectedClassroomName))
                               .findFirst()
                               .orElse(null);

        // 2. Yerleştirilecek öğrencileri, önceden hesaplanan haritadan al
        List<String> studentsToSeat = placement.studentIds(); 
        
        // 3. Görselleştirme bileşenine verileri gönder
        seatingPanel.setSeatingData(
            studentsToSeat, 
            selectedRoom.capacity(), // Kapasite
            selectedRoom.en(),       // Masa eni (Sütun)
            selectedRoom.boy(),      // Masa boyu (Satır)
            selectedRoom.yapi()      // Masa yapısı (Grup)
        );
        
        // Bilgilendirme mesajı
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Yerleşim planı oluşturuldu. Yerleştirilen öğrenci sayısı: " + studentsToSeat.size(), 
            "Başarılı", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        
    } catch (Exception ex) {
        ex.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Görselleştirme hatası: " + ex.getMessage(), 
            "Hata", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed

        PrintStream out;
        try { out = new PrintStream(System.out, true, "UTF-8"); }
        catch (UnsupportedEncodingException e) { out = System.out; }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Files (*.xls, *.xlsx)", "xls", "xlsx"));
        if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = fileChooser.getSelectedFile();
        DataFormatter formatter = new DataFormatter();

        // 🔴 ŞEMA AYARLI bağlantı (coordinator’da constructor ile set edilen alan)
        try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {

            DbUtil.logSearchPath(conn); // debug: "computer, public" vb.

            // İstersen TRUNCATE (tamamen sıfırla)
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("TRUNCATE TABLE dersler RESTART IDENTITY CASCADE");
                System.out.println("dersler tablosu sıfırlandı (şema: "
                    +DbUtil.schemaForDepartment(currentUserDepartment) + ").");
            }

            // 🔁 İki seçenek: Sadece INSERT veya UPSERT
            // 1) Sadece INSERT (mevcut koddaki gibi):
        // final String sql = "INSERT INTO dersler (ders_kodu, ders_adi, ogretim_elemani, sinif) VALUES (?, ?, ?, ?)";

        // 2) Önerilen: UPSERT (ders_kodu UNIQUE ise çakışanda günceller)
        final String sql = """
        INSERT INTO dersler (ders_kodu, ders_adi, ogretim_elemani, sinif)
        VALUES (?, ?, ?, ?)
        ON CONFLICT (ders_kodu) DO UPDATE SET
        ders_adi         = EXCLUDED.ders_adi,
        ogretim_elemani  = EXCLUDED.ogretim_elemani,
        sinif            = EXCLUDED.sinif
        """;

        int basariliKayitSayisi = 0;
        int atlananSatirSayisi  = 0;

        // aktif sınıf başlığı takibi
        String aktifSinif = "";

        // Başlık adlarının index’i
        Map<String, Integer> columnMap = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(selectedFile);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            Workbook workbook;
            String lname = selectedFile.getName().toLowerCase();
            if (lname.endsWith(".xlsx"))      workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(fis);
            else if (lname.endsWith(".xls"))  workbook = new org.apache.poi.hssf.usermodel.HSSFWorkbook(fis);
            else throw new IllegalArgumentException("Sadece .xls veya .xlsx dosyaları desteklenir!");

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();

                String firstCellValue = formatter.formatCellValue(row.getCell(0)).trim();

                // 1) Sınıf/Seçmeli başlıkları
            if (firstCellValue.matches("^\\d\\.\\s*Sınıf$")
                || firstCellValue.equals("SEÇMELİ DERS")
                || firstCellValue.equals("SEÇİMLİK DERS")
                || firstCellValue.matches("^\\d\\.\\s*Yıl$")) {

                aktifSinif = firstCellValue;
                columnMap.clear();
                out.println("Yeni sınıf başlığı: " + aktifSinif);
                continue;
            }

            // 2) Sütun başlıkları
        if (firstCellValue.equals("DERS KODU")) {
            out.println("Başlık satırı yakalandı. Eşleştiriliyor…");
            String[] required = {"DERS KODU", "DERSİN ADI", "DERSİ VEREN ÖĞR. ELEMANI"};
            columnMap.clear();

            for (Cell cell : row) {
                String header = formatter.formatCellValue(cell).trim();
                for (String req : required) {
                    if (header.equals(req)) {
                        columnMap.put(req, cell.getColumnIndex());
                        break;
                    }
                }
            }
            if (columnMap.size() != required.length) {
                out.println("HATA: Gerekli başlıklar bulunamadı; blok atlandı.");
                columnMap.clear();
            }
            continue;
        }

        // 3) Veri satırı
        if (aktifSinif.isEmpty() || columnMap.isEmpty()) {
            atlananSatirSayisi++;
            continue;
        }

        Integer iKod  = columnMap.get("DERS KODU");
        Integer iAdi  = columnMap.get("DERSİN ADI");
        Integer iHoca = columnMap.get("DERSİ VEREN ÖĞR. ELEMANI");
        if (iKod == null || iAdi == null || iHoca == null) {
            atlananSatirSayisi++;
            continue;
        }

        String dersKodu       = formatter.formatCellValue(row.getCell(iKod)).trim();
        String dersAdi        = formatter.formatCellValue(row.getCell(iAdi)).trim();
        String ogretimElemani = formatter.formatCellValue(row.getCell(iHoca)).trim();

        if (dersKodu.isEmpty() || dersAdi.isEmpty()) {
            atlananSatirSayisi++;
            continue;
        }

        try {
            pstmt.setString(1, dersKodu);
            pstmt.setString(2, dersAdi);
            pstmt.setString(3, ogretimElemani);
            pstmt.setString(4, aktifSinif);
            pstmt.addBatch();
            basariliKayitSayisi++;

            if (basariliKayitSayisi % 200 == 0) {
                pstmt.executeBatch();
                conn.commit();
                pstmt.clearBatch();
            }
        } catch (SQLException e) {
            // INSERT modundaysan duplicate yakalayabilirsin; UPSERT’te genelde gelmez
            out.println("Satır atlandı: " + e.getMessage());
            pstmt.clearBatch();
            conn.rollback();
            basariliKayitSayisi--;
            atlananSatirSayisi++;
        }
        }

        // kalan batch
        pstmt.executeBatch();
        conn.commit();
        workbook.close();

        ders1 = true;
        jPanel4.setVisible(true);
        jButton2.setVisible(true);
        jLabel17.setVisible(true);
        if (ogr1) {
            jPanel6.setVisible(true);
            jButton8.setVisible(true);
           
        }

        JOptionPane.showMessageDialog(this,
            "Ders listesi içe aktarıldı (şema: "
            +DbUtil.schemaForDepartment(currentUserDepartment) + ").\n"
            + "Kayıt: " + basariliKayitSayisi + " | Atlanan: " + atlananSatirSayisi);

        } catch (Exception e) {
            try { if (!conn.getAutoCommit()) conn.rollback(); } catch (SQLException ignore) {}
            e.printStackTrace(out);
            JOptionPane.showMessageDialog(this, "Veri İşleme Hatası: " + e.getMessage());
        }

        } catch (Exception outer) {
            outer.printStackTrace(out);
            JOptionPane.showMessageDialog(this, "Bağlantı/Şema hatası: " + outer.getMessage());
        }

    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton3MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MouseReleased
        jButton3.setBackground(new Color(90,113,135));
    }//GEN-LAST:event_jButton3MouseReleased

    private void jButton3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MousePressed
        jButton3.setBackground(new Color(95,118,140));
    }//GEN-LAST:event_jButton3MousePressed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
        java.awt.CardLayout cl = (java.awt.CardLayout)(contentPanel.getLayout());
        cl.show(contentPanel, "card8"); // Bu, görselleştirme sayfanızın kartıdır.

        // 1. seatingPanel'in tekil başlatılmasını kontrol et.
        if (seatingPanel == null) {

            // HATA KONTROLÜ (Daha önce çözdüğünüzü varsayıyorum, ama tekrar kontrol edin)
            if (this.jPanelSeatingContainer == null) {
                System.err.println("KRİTİK HATA: jPanelSeatingContainer hala NULL. NetBeans bileşen adını düzeltin.");
                return;
            }

            // *** BAŞLATMA VE ATAMA BURADA OLMALIDIR ***
            seatingPanel = new SeatingPanel();
            // ********************************************

            javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(seatingPanel);

            this.jPanelSeatingContainer.setLayout(new java.awt.BorderLayout());
            this.jPanelSeatingContainer.add(scrollPane, java.awt.BorderLayout.CENTER);

            this.jPanelSeatingContainer.revalidate();
            this.jPanelSeatingContainer.repaint();
        }

        // 2. Verileri Yükle
        loadVisualizationData();

        // Deneme: Başlatılıp başlatılmadığını kontrol edin
        if (seatingPanel != null) {
            System.out.println("DEBUG: jButton15 tıklandıktan sonra seatingPanel BAŞARILI.");
        } else {
            System.out.println("DEBUG: jButton15 tıklandıktan sonra seatingPanel BAŞARISIZ.");
        }
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jButton15MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton15MouseReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton15MouseReleased

    private void jButton15MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton15MousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton15MousePressed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        CardLayout cl = (CardLayout)(contentPanel.getLayout());
        cl.show(contentPanel, "card5");

        // TODO add your handling code here:
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton11MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton11MouseReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton11MouseReleased

    private void jButton11MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton11MousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton11MousePressed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        CardLayout cl = (CardLayout)(contentPanel.getLayout());

        // 1. Kullanıcıdan Varsayılan Süreyi Al
        int defaultDuration = getDersSuresiInput();

        if (defaultDuration == -1) {
            // Kullanıcı İptal'e bastı, ekranı açmadan geri dön
            JOptionPane.showMessageDialog(null, "Sınav programı oluşturma işlemi iptal edildi.", "İptal", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            // 2. CardLayout ile Sınav Programı Kısıtlar ekranını göster
            cl.show(contentPanel, "card4");

            // 3. Ders Seçimi JTable'ını Alınan Süreyle Doldur
            // jTableDersSecimi'nin Sınav Programı Kısıtlar panelindeki ana tablo olduğunu varsayıyoruz.
            fillDersSecimiTable(jTableDersSecimi, defaultDuration);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Ders listesi yüklenirken kritik bir hata oluştu: " + e.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }

        // TODO add your handling code here:
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton8MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton8MouseReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton8MouseReleased

    private void jButton8MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton8MousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton8MousePressed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        CardLayout cl = (CardLayout)(contentPanel.getLayout());
        cl.show(contentPanel, "card3");        // TODO add your handling code here:
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton7MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton7MouseReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton7MouseReleased

    private void jButton7MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton7MousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton7MousePressed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed

        this.dispose();
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton9MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton9MouseReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton9MouseReleased

    private void jButton9MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton9MousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton9MousePressed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // Konsol çıktı (UTF-8)
        PrintStream out;
        try { out = new PrintStream(System.out, true, "UTF-8"); }
        catch (UnsupportedEncodingException e) { out = System.out; }

        // 1) Dosya seç
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Excel Files (*.xls, *.xlsx)", "xls", "xlsx");
        fileChooser.setFileFilter(filter);
        int result = fileChooser.showOpenDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = fileChooser.getSelectedFile();
        DataFormatter formatter = new DataFormatter();

        // 2) ŞEMA AYARLI bağlantı aç (kritik nokta!)
        //  - currentUserDepartment: login sonrası users.department'tan gelen değer ("computer","software",...)
        try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {

            // (Opsiyonel) aktif search_path log’u
            DbUtil.logSearchPath(conn); // "computer, public" gibi

            // 3) UPSERT SQL'leri (çakışmalarda güncelle)
        String sqlStudent = """
        INSERT INTO students (ogrenci_no, ad_soyad, sinif)
        VALUES (?, ?, ?)
        ON CONFLICT (ogrenci_no) DO UPDATE
        SET ad_soyad = EXCLUDED.ad_soyad,
        sinif    = EXCLUDED.sinif
        """;
        String sqlRelation = """
        INSERT INTO ogrenci_ders (ogrenci_no, ders_kodu)
        VALUES (?, ?)
        ON CONFLICT DO NOTHING
        """;

        int basariliOgrenciKaydi = 0;
        int basariliDersKaydi = 0;
        int atlananSatirSayisi = 0;

        try (FileInputStream fis = new FileInputStream(selectedFile);
            PreparedStatement pstmtStudent  = conn.prepareStatement(sqlStudent);
            PreparedStatement pstmtRelation = conn.prepareStatement(sqlRelation)) {

            conn.setAutoCommit(false);

            // 4) Workbook/Sayfa
        Workbook workbook;
        String nameL = selectedFile.getName().toLowerCase();
        if (nameL.endsWith(".xlsx")) {
            workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(fis);
        } else if (nameL.endsWith(".xls")) {
            workbook = new org.apache.poi.hssf.usermodel.HSSFWorkbook(fis);
        } else {
            throw new IllegalArgumentException("Sadece .xls veya .xlsx dosyaları desteklenir!");
        }

        Sheet sheet = workbook.getSheetAt(0);
        Iterator<Row> rowIterator = sheet.iterator();
        if (rowIterator.hasNext()) rowIterator.next(); // başlık satırı

        final int BATCH_SIZE = 500; // performans için
        int batchCount = 0;

        // 5) Satırları işle
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            String ogrenciNo = formatter.formatCellValue(row.getCell(0)).trim();
            String adSoyad   = formatter.formatCellValue(row.getCell(1)).trim();
            String sinif     = formatter.formatCellValue(row.getCell(2)).trim();
            String dersKodu  = formatter.formatCellValue(row.getCell(3)).trim();

            if (ogrenciNo.isEmpty() || adSoyad.isEmpty() || dersKodu.isEmpty()) {
                out.println("UYARI: Öğrenci No / Ad Soyad / Ders Kodu boş; satır atlandı.");
                atlananSatirSayisi++;
                continue;
            }

            // students
            pstmtStudent.setString(1, ogrenciNo);
            pstmtStudent.setString(2, adSoyad);
            pstmtStudent.setString(3, sinif.isEmpty() ? null : sinif);
            pstmtStudent.addBatch();
            basariliOgrenciKaydi++;

            // ogrenci_ders
            pstmtRelation.setString(1, ogrenciNo);
            pstmtRelation.setString(2, dersKodu);
            pstmtRelation.addBatch();
            basariliDersKaydi++;

            batchCount++;
            if (batchCount % BATCH_SIZE == 0) {
                pstmtStudent.executeBatch();
                pstmtRelation.executeBatch();
                conn.commit();
                pstmtStudent.clearBatch();
                pstmtRelation.clearBatch();
            }
        }

        // Kalan batch'leri yaz
        pstmtStudent.executeBatch();
        pstmtRelation.executeBatch();
        conn.commit();

        workbook.close();

        // GUI güncellemelerin
        ogr1 = true;
        if (ogr1) {
            jPanel13.setVisible(true);
            jButton7.setVisible(true);
           
            if (ders1) {
                jPanel6.setVisible(true);
                jButton8.setVisible(true);
             
            }
        }

        JOptionPane.showMessageDialog(null,
            "Excel içe aktarıldı (şema: " + DbUtil.schemaForDepartment(currentUserDepartment) + ").\n" +
            "Öğrenci kayıt denemesi: " + basariliOgrenciKaydi +
            "\nDers ilişkisi kayıt: " + basariliDersKaydi +
            "\nAtlanan satır: " + atlananSatirSayisi
        );

        } catch (Exception e) {
            // Aynı connection üzerinden rollback (AYNI conn — yeni conn AÇMA!)
            try {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                    out.println("Hata nedeniyle rollback uygulandı.");
                }
            } catch (SQLException re) {
                out.println("Rollback hatası: " + re.getMessage());
            }
            e.printStackTrace(out);
            JOptionPane.showMessageDialog(null, "Veri İşleme Hatası: " + e.getMessage());
        }

        } catch (Exception outer) {
            outer.printStackTrace(out);
            JOptionPane.showMessageDialog(null, "Bağlantı/Şema Hatası: " + outer.getMessage());
        }

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton1MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseReleased
        jButton1.setBackground(new Color(90,113,135));
    }//GEN-LAST:event_jButton1MouseReleased

    private void jButton1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MousePressed
        jButton1.setBackground(new Color(95,118,140));
    }//GEN-LAST:event_jButton1MousePressed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        CardLayout cl = (CardLayout)(contentPanel.getLayout());
        cl.show(contentPanel, "card1");
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton5MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton5MouseReleased
        jButton5.setBackground(new Color(90,113,135));
    }//GEN-LAST:event_jButton5MouseReleased

    private void jButton5MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton5MousePressed
        jButton5.setBackground(new Color(95,118,140));
    }//GEN-LAST:event_jButton5MousePressed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        CardLayout cl = (CardLayout)(contentPanel.getLayout());
        cl.show(contentPanel, "card2");

        loadDersListesi(jTable1);

    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton2MouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MouseReleased
        jButton2.setBackground(new Color(90,113,135));
    }//GEN-LAST:event_jButton2MouseReleased

    private void jButton2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MousePressed
        jButton2.setBackground(new Color(95,118,140));
    }//GEN-LAST:event_jButton2MousePressed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
            // Örneğin panel adı jPanel1
            
    jComboBoxExam.setVisible(false);
    jComboBoxClassroom.setVisible(false);
    jButton12.setVisible(false);
    jButton13.setVisible(false);
    
    JPanel panel = jPanelSeatingContainer;

    // PDF dosyasının kaydedileceği yer
    String pdfPath = "oturmaplani.pdf";

    try {
        // Panelin boyutuna göre BufferedImage oluştur
        BufferedImage buf = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = buf.createGraphics();
        panel.printAll(g2);  // panel ve içindekiler çizilsin
        g2.dispose();

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
        document.open();

        // BufferedImage'dan iText Image oluştur
        com.itextpdf.text.Image img = com.itextpdf.text.Image.getInstance(buf, null);
        // PDF sayfa boyutuna uygun ölçekle
        img.scaleToFit(document.getPageSize().getWidth() - 20, document.getPageSize().getHeight() - 20);
        img.setAlignment(com.itextpdf.text.Image.ALIGN_CENTER);

        document.add(img);
        document.close();

        JOptionPane.showMessageDialog(this, "PDF oluşturuldu: " + pdfPath);

    } catch (IOException | DocumentException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
    }
        jComboBoxExam.setVisible(true);
    jComboBoxClassroom.setVisible(true);
      jButton12.setVisible(true);
    jButton13.setVisible(true);
    }//GEN-LAST:event_jButton13ActionPerformed

    private void loadVisualizationData() {
    try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment)) {
        
        // 1. Programlama metadatasını çek
        ExamSchedulerPg.Meta meta = ExamSchedulerPg.fetchLatestMeta(conn);
        if (meta == null) {
             javax.swing.JOptionPane.showMessageDialog(this, "Önce bir sınav programı oluşturulmalıdır.", "Hata", javax.swing.JOptionPane.ERROR_MESSAGE);
             return;
        }
        
        // 2. Dersleri ve Derslikleri çek
        List<ExamSchedulerPg.Course> courses = ExamSchedulerPg.fetchIncludedCourses(conn);
        List<ExamSchedulerPg.Classroom> dbRooms = ExamSchedulerPg.fetchClassrooms(conn);
        
        if (courses.isEmpty() || dbRooms.isEmpty()) {
             javax.swing.JOptionPane.showMessageDialog(this, "Sınav programı veya derslik bilgisi eksik.", "Hata", javax.swing.JOptionPane.ERROR_MESSAGE);
             return;
        }
        
        // 3. Programlama anında oluşan Scheduled listesini tekrar üret (derslik atamalarını görmek için)
        // Gün aralığını oluştur
        List<java.time.LocalDate> selectedDays = java.time.temporal.ChronoUnit.DAYS.between(meta.startDate(), meta.endDate()) >= 0 ? 
            meta.startDate().datesUntil(meta.endDate().plusDays(1)).collect(java.util.stream.Collectors.toList()) : 
            java.util.List.of(meta.startDate());
            
        List<ExamSchedulerPg.Scheduled> allScheduled = ExamSchedulerPg.schedule(
            courses, meta, 
            selectedDays,
            dbRooms, 
            java.time.LocalTime.of(9,0),
            true, conn
        );
        
        // 4. Ders koduna göre grupla (birden fazla zaman slotu olabilir)
        scheduledExamsByCode = allScheduled.stream()
                                            .collect(java.util.stream.Collectors.groupingBy(ExamSchedulerPg.Scheduled::code));

        // 5. jComboBoxExam'ı doldur
        jComboBoxExam.removeAllItems();
        scheduledExamsByCode.keySet().stream()
                            .sorted()
                            .forEach(jComboBoxExam::addItem);
        
        // Başlangıç değerlerini ayarla
        if (jComboBoxExam.getItemCount() > 0) {
            jComboBoxExam.setSelectedIndex(0);
            // Manuel olarak ilk seçimi tetikle
            jComboBoxExamActionPerformed(null); 
        }

    } catch (Exception ex) {
        ex.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this, "Görselleştirme verileri yüklenirken hata oluştu: " + ex.getMessage(), "Hata", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
    
    private boolean deleteClassroom(int sinifId) {
        // SQL DELETE sorgusu
        String SQL_DELETE = "DELETE FROM classrooms WHERE sinif_id = ?";
        
        try (Connection conn = DbUtil.openConnForUserDept(currentUserDepartment);
             PreparedStatement pstmt = conn.prepareStatement(SQL_DELETE)) {
            
            pstmt.setInt(1, sinifId);
            
            int affectedRows = pstmt.executeUpdate();
            
            return affectedRows > 0; // Bir veya daha fazla satır etkilendiyse başarılı demektir.
            
        } catch (SQLException e) {
            e.printStackTrace();
            // Hata oluşursa kullanıcıya bilgiyi SİL butonu mantığı içinde veriyoruz.
            return false;
        }
    }
    
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Coordinator("computer").setVisible(true));
    }
    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentPanel;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBoxClassroom;
    private javax.swing.JComboBox<String> jComboBoxExam;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel jPanelSeatingContainer;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTableDersSecimi;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    private org.jdesktop.swingx.JXMonthView jXMonthView1;
    private javax.swing.JPanel sidebarPanel;
    // End of variables declaration//GEN-END:variables
}
