package CookStoryUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.net.MalformedURLException;
import java.net.URL;
import java.sql.*;

public class CookStoryApp1 extends JFrame {
    private JTextArea recipeArea, descriptionArea;
    private JLabel imageLabel, ratingLabel;
    private JComboBox<String> myRatingComboBox;
    private JButton editButton, bookmarkButton;
    private String recipeName; // 레시피 이름을 저장할 변수
    private String recipeType; // 레시피 유형을 저장할 변수
    private String photoPath; // 사진 경로를 저장할 변수

    // 데이터베이스 연결 정보
    private static final String DB_URL = "jdbc:mysql://localhost:3306/cookingrecipe";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "@ookk1205";

    public CookStoryApp1(String photoPath, int mark, String material, String description, String recipeName, String recipeType) {
        this.recipeName = recipeName; // 레시피 이름 초기화
        this.recipeType = recipeType; // 레시피 유형 초기화
        this.photoPath = photoPath; // 사진 경로 초기화

        // 프레임 설정
        setTitle("Cook Story");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // 창을 닫을 때 이 창만 닫힘
        setSize(500, 600);
        getContentPane().setBackground(new Color(210, 240, 210));
        setLayout(new BorderLayout());

        // 좌측 패널 (이미지, 평점, 설명)
        JPanel leftPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 파일 경로 확인
        System.out.println("이미지 경로: " + photoPath);  // 경로 출력

        // 요리 이미지 표시
        ImageIcon imageIcon = null;
        try {
            URL imageUrl = new URL(photoPath);
            imageIcon = new ImageIcon(imageUrl);
        } catch (MalformedURLException e) {
            // URL이 잘못되었거나 이미지 로딩 실패 시 기본 이미지 사용
            System.out.println("이미지 파일을 찾을 수 없습니다: " + photoPath);
            imageIcon = new ImageIcon("C:/path/to/your/default_image.png"); // 기본 이미지 경로를 설정하세요.
        }

        // 이미지 크기 조정
        if (imageIcon != null) {
            Image image = imageIcon.getImage();
            Image resizedImage = image.getScaledInstance(150, 150, Image.SCALE_SMOOTH); // 너비 150, 높이 150으로 조정
            imageIcon = new ImageIcon(resizedImage);
        }

        imageLabel = new JLabel(imageIcon);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        leftPanel.add(imageLabel, gbc);

        // 평점 레이블
        JLabel ratingTitleLabel = new JLabel("평점:");
        ratingLabel = new JLabel(String.valueOf(mark));
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        leftPanel.add(ratingTitleLabel, gbc);
        
        gbc.gridx = 1;
        leftPanel.add(ratingLabel, gbc);

        // 내 평점 추가 (콤보박스)
        JLabel myRatingLabel = new JLabel("내 평점");
        myRatingComboBox = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        leftPanel.add(myRatingLabel, gbc);

        gbc.gridx = 1;
        leftPanel.add(myRatingComboBox, gbc);

        // 평점 변경 시 레이블 업데이트
        myRatingComboBox.addActionListener(e -> ratingLabel.setText((String) myRatingComboBox.getSelectedItem()));

        // 요리 설명 텍스트 영역
        descriptionArea = new JTextArea(description);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createTitledBorder("요리 재료"));
        descriptionArea.setEditable(false); // 수정 불가능하게 설정
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        leftPanel.add(new JScrollPane(descriptionArea), gbc);

        // 찜하기, 수정, 삭제 버튼 (버튼들 추가)
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 5, 5)); // 1행 3열
        bookmarkButton = new JButton("찜 하기");
        editButton = new JButton("수정");
        JButton deleteButton = new JButton("삭제");
        
        buttonPanel.add(bookmarkButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        leftPanel.add(buttonPanel, gbc);

        add(leftPanel, BorderLayout.WEST);

        // 요리 레시피 텍스트 영역
        recipeArea = new JTextArea(material);
        recipeArea.setLineWrap(true);
        recipeArea.setWrapStyleWord(true);
        recipeArea.setBorder(BorderFactory.createTitledBorder("요리 방법"));
        recipeArea.setEditable(false); // 수정 불가능하게 설정
        add(new JScrollPane(recipeArea), BorderLayout.CENTER);

        // 찜하기 버튼 기능
        bookmarkButton.addActionListener(e -> {
            if (isRecipeBookmarked(recipeName)) {
                removeRecipeFromBookmark(recipeName);
                bookmarkButton.setText("찜 하기");
                JOptionPane.showMessageDialog(this, "찜 목록에서 해제되었습니다!");
            } else {
                addRecipeToBookmarkDatabase(recipeName, recipeType);
                bookmarkButton.setText("찜 해제");
                JOptionPane.showMessageDialog(this, "찜 목록에 추가되었습니다!");
            }
        });

        // 수정 버튼 기능
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                enableEditing(true); // 입력 필드를 수정 가능하도록 설정
                editButton.setText("저장");
                // 기존의 모든 리스너 제거
                for (ActionListener al : editButton.getActionListeners()) {
                    editButton.removeActionListener(al);
                }
                // 저장 기능 추가
                editButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        saveChanges(); // 변경 내용을 저장
                    }
                });
            }
        });

        // 삭제 버튼 기능
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int response = JOptionPane.showConfirmDialog(CookStoryApp1.this, "정말로 이 레시피를 삭제하시겠습니까?", "삭제 확인", JOptionPane.YES_NO_OPTION);
                if (response == JOptionPane.YES_OPTION) {
                    deleteRecipeFromDatabase(recipeName); // 데이터베이스에서 삭제
                    JOptionPane.showMessageDialog(CookStoryApp1.this, "레시피가 삭제되었습니다.");
                    dispose(); // 창 닫기
                }
            }
        });

        // 프레임 표시
        setVisible(true);
    }

    // 입력 필드를 수정 가능하도록 설정하는 메서드
    private void enableEditing(boolean enable) {
        descriptionArea.setEditable(enable);
        recipeArea.setEditable(enable);
        myRatingComboBox.setEnabled(enable);
    }

    // 레시피를 데이터베이스에서 업데이트하는 메서드
    private void saveChanges() {
        String newPhotoPath = photoPath; // 기존 사진 경로 사용
        int newMark = Integer.parseInt(ratingLabel.getText());
        String newMaterial = recipeArea.getText();
        String newDescription = descriptionArea.getText();

        // 데이터베이스에 업데이트
        updateRecipeInDatabase(newPhotoPath, newMark, newMaterial, newDescription, recipeName);

        JOptionPane.showMessageDialog(this, "변경 내용이 저장되었습니다.");

        // 저장 버튼을 다시 수정 버튼으로 변경
        editButton.setText("수정");

        // 다시 수정 불가능하게 설정
        enableEditing(false);

        // 기존의 모든 리스너 제거
        for (ActionListener al : editButton.getActionListeners()) {
            editButton.removeActionListener(al);
        }

        // 수정 기능 추가
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                enableEditing(true); // 입력 필드를 다시 수정 가능하도록 설정
                editButton.setText("저장");
                // 기존의 모든 리스너 제거
                for (ActionListener al : editButton.getActionListeners()) {
                    editButton.removeActionListener(al);
                }
                editButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        saveChanges(); // 변경 내용을 저장
                    }
                });
            }
        });
    }

    // 레시피를 데이터베이스에서 업데이트하는 메서드
    private void updateRecipeInDatabase(String photoPath, int mark, String material, String description, String recipeName) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String sql = "UPDATE recipelist SET photo = ?, mark = ?, material = ?, description = ? WHERE recipename = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, photoPath);
                pstmt.setInt(2, mark);
                pstmt.setString(3, material);
                pstmt.setString(4, description);
                pstmt.setString(5, recipeName);
                pstmt.executeUpdate(); // 업데이트 실행
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "업데이트에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 레시피를 데이터베이스에서 삭제하는 메서드
    private void deleteRecipeFromDatabase(String recipeName) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String sql = "DELETE FROM recipelist WHERE recipename = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, recipeName);
                int rowsDeleted = pstmt.executeUpdate(); // 삭제 실행

                if (rowsDeleted > 0) {
                    System.out.println("레시피가 성공적으로 삭제되었습니다.");
                } else {
                    System.out.println("레시피를 찾을 수 없습니다.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "삭제에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 즐겨찾기 데이터베이스에 레시피를 추가하는 메서드
    private void addRecipeToBookmarkDatabase(String recipeName, String recipeType) {
        String bookmarkUrl = "jdbc:mysql://localhost:3306/bookmark";
        try (Connection conn = DriverManager.getConnection(bookmarkUrl, DB_USERNAME, DB_PASSWORD)) {
            String sql = "INSERT INTO yo8822 (recipename, type) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, recipeName);
                pstmt.setString(2, recipeType);
                pstmt.executeUpdate(); // 삽입 실행
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "즐겨찾기에 추가하는 데 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 레시피가 찜 목록에 있는지 확인하는 메서드
    private boolean isRecipeBookmarked(String recipeName) {
        String bookmarkUrl = "jdbc:mysql://localhost:3306/bookmark";
        try (Connection conn = DriverManager.getConnection(bookmarkUrl, DB_USERNAME, DB_PASSWORD)) {
            String sql = "SELECT COUNT(*) FROM yo8822 WHERE recipename = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, recipeName);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt(1) > 0; // 레시피가 즐겨찾기에 있으면 true 반환
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "즐겨찾기 확인 중 오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
        return false; // 즐겨찾기에 없으면 false 반환
    }

    // 즐겨찾기에서 레시피를 제거하는 메서드
    private void removeRecipeFromBookmark(String recipeName) {
        String bookmarkUrl = "jdbc:mysql://localhost:3306/bookmark";
        try (Connection conn = DriverManager.getConnection(bookmarkUrl, DB_USERNAME, DB_PASSWORD)) {
            String sql = "DELETE FROM yo8822 WHERE recipename = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, recipeName);
                pstmt.executeUpdate(); // 삭제 실행
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "즐겨찾기에서 제거하는 데 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }
}
