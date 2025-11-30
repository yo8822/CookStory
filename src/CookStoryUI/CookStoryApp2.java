package CookStoryUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CookStoryApp2 {
    private JFrame frame;
    private JTextField recipeNameField, recipeTimeField, imageUrlField;
    private JTextArea recipeArea, descriptionArea;
    private JLabel imageLabel;
    private Connection connection;

    public CookStoryApp2() {
        // 데이터베이스 연결
        connectToDatabase();

        // 프레임 설정
        frame = new JFrame("Cook Story");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(600, 600);
        frame.getContentPane().setBackground(new Color(210, 240, 210));
        frame.setLayout(new BorderLayout());

        // 좌측 패널 (이미지, 설명, 버튼)
        JPanel leftPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 요리 이미지 표시
        imageLabel = new JLabel("요리 이미지");
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        leftPanel.add(imageLabel, gbc);

        // 이미지 URL 입력 칸 (크기 고정)
        JPanel imageUrlPanel = new JPanel(new BorderLayout());
        imageUrlField = new JTextField();
        imageUrlField.setPreferredSize(new Dimension(200, 25)); // 크기 고정
        imageUrlPanel.add(imageUrlField, BorderLayout.CENTER);
        imageUrlPanel.setBorder(BorderFactory.createTitledBorder("이미지 URL"));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        leftPanel.add(imageUrlPanel, gbc);

        // 카테고리 선택 콤보박스 (요리 이미지와 요리 시간 사이에 위치하도록 수정)
        String[] categories = {"한식", "중식", "양식", "일식", "기타"};
        JComboBox<String> categoryComboBox = new JComboBox<>(categories);
        categoryComboBox.setBorder(BorderFactory.createTitledBorder("카테고리"));
        gbc.gridx = 0;
        gbc.gridy = 2;  // 카테고리가 요리 이미지와 요리 시간 사이에 위치하도록 설정
        gbc.gridwidth = 2;
        leftPanel.add(categoryComboBox, gbc);

        // 요리 이름 입력 칸
        recipeNameField = new JTextField();
        recipeNameField.setBorder(BorderFactory.createTitledBorder("요리 이름"));
        gbc.gridx = 0;
        gbc.gridy = 3;
        leftPanel.add(recipeNameField, gbc);

        // 요리 시간 입력 칸
        recipeTimeField = new JTextField();
        recipeTimeField.setBorder(BorderFactory.createTitledBorder("요리 시간"));
        gbc.gridx = 0;
        gbc.gridy = 4;
        leftPanel.add(recipeTimeField, gbc);

        // 요리 설명 텍스트 영역
        descriptionArea = new JTextArea();
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createTitledBorder("요리 재료"));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        leftPanel.add(new JScrollPane(descriptionArea), gbc);

        // 버튼 패널 (FlowLayout으로 크기 조정 가능하게 변경)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10)); // 버튼 간 간격 설정
        JButton addButton = new JButton("추가");
        JButton loadImageButton = new JButton("이미지 불러오기");

        // '추가' 버튼 크기 조정
        addButton.setPreferredSize(new Dimension(70, 30)); // 너비 70, 높이 30
        
        // '이미지 불러오기' 버튼 크기 늘리기
        loadImageButton.setPreferredSize(new Dimension(150, 30)); // 너비 150, 높이 30

        // 버튼 패널에 추가
        buttonPanel.add(addButton);
        buttonPanel.add(loadImageButton);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        leftPanel.add(buttonPanel, gbc);

        frame.add(leftPanel, BorderLayout.WEST);

        // 요리 레시피 텍스트 영역 (오른쪽)
        recipeArea = new JTextArea("");
        recipeArea.setLineWrap(true);
        recipeArea.setWrapStyleWord(true);
        recipeArea.setBorder(BorderFactory.createTitledBorder("요리 방법"));
        frame.add(new JScrollPane(recipeArea), BorderLayout.CENTER);

        // 버튼 동작 정의
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String recipeName = recipeNameField.getText().trim();
                String recipeTime = recipeTimeField.getText().trim();
                String recipeDescription = descriptionArea.getText().trim();
                String recipeMaterial = recipeArea.getText().trim();
                String imageUrl = imageUrlField.getText().trim();
                String selectedCategory = (String) categoryComboBox.getSelectedItem(); // 카테고리 선택 값

                if (!recipeName.isEmpty() && !recipeTime.isEmpty() && !recipeDescription.isEmpty() && !recipeMaterial.isEmpty()) {
                    // 카테고리 값은 'type'으로 저장
                    addRecipeToDatabase(recipeName, recipeTime, recipeDescription, recipeMaterial, imageUrl, selectedCategory);
                    JOptionPane.showMessageDialog(frame, "레시피가 추가되었습니다!");
                } else {
                    JOptionPane.showMessageDialog(frame, "모든 필드를 입력해주세요.", "입력 오류", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        loadImageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String imageUrl = imageUrlField.getText();
                if (!imageUrl.isEmpty()) {
                    try {
                        // URL에서 이미지 로드
                        ImageIcon imageIcon = new ImageIcon(new URL(imageUrl));
                        Image img = imageIcon.getImage();
                        Image resizedImg = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH); // 크기 조정
                        ImageIcon resizedIcon = new ImageIcon(resizedImg);
                        
                        imageLabel.setIcon(resizedIcon);
                        imageLabel.setText(null); // 텍스트 제거
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "이미지를 불러올 수 없습니다: " + ex.getMessage());
                    }
                } else {
                    JOptionPane.showMessageDialog(frame, "이미지 URL을 입력해주세요.");
                }
            }
        });

        // 프레임 표시
        frame.setVisible(true);
    }

    private void connectToDatabase() {
        try {
            // 데이터베이스 연결 설정 (MySQL 연결)
            String url = "jdbc:mysql://localhost:3306/cookingrecipe";  // MySQL 데이터베이스 URL
            String username = "root";  // MySQL 계정 아이디
            String password = "@ookk1205";  // MySQL 비밀번호
            connection = DriverManager.getConnection(url, username, password);
            System.out.println("Database connected.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 레시피 데이터베이스에 추가
    private void addRecipeToDatabase(String name, String time, String description, String material, String imageUrl, String category) {
        try {
            String sql = "INSERT INTO recipelist (recipename, time, description, material, photo, user, mark, type) VALUES (?, ?, ?, ?, ?, 'root', 0, ?)";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, name);
            statement.setInt(2, Integer.parseInt(time)); // time은 정수형이므로 정수로 변환
            statement.setString(3, description);
            statement.setString(4, material);
            statement.setString(5, imageUrl);
            statement.setString(6, category); // 카테고리 값 추가
            statement.executeUpdate();
            JOptionPane.showMessageDialog(frame, "레시피가 추가되었습니다!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "레시피 추가 실패.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "요리 시간을 올바르게 입력해주세요.", "입력 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CookStoryApp2());
    }
}
