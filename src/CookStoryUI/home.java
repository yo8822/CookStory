package CookStoryUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class home extends JFrame {

    private JTextField searchField;
    private JPanel categoryPanel;
    private JPanel recipePanel;
    private JPanel mainContentPanel;
    private JPanel navBarPanel;
    private JScrollPane scrollPane; // JScrollPane 추가
    private JPanel resultPanel; // 검색 결과 패널
    private ArrayList<Recipe> allRecipes;

    public home() {
        setupMainFrame();
        setupSearchPanel();
        setupCategoryPanel();
        setupRecipePanel();
        setupNavBarPanel();

        // 메인 프레임에 패널 배치
        add(mainContentPanel, BorderLayout.CENTER);
        add(navBarPanel, BorderLayout.SOUTH);

        // 데이터베이스에서 레시피 목록 로드
        loadRecipesFromDatabase();

        // 추천 레시피를 화면에 표시
        displayTopRatedRecipes();

        // 처음 실행 시 검색창에 포커스되지 않도록 설정
        searchField.setFocusable(false);
        searchField.setFocusable(true);
    }

    private void setupMainFrame() {
        setTitle("Recipe App");
        setSize(400, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BorderLayout());
        mainContentPanel.setBackground(Color.WHITE);
    }

    private void setupSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchPanel.setBackground(Color.WHITE);
        searchField = new JTextField("🔍 재료나 요리를 검색해보세요", 20);
        searchField.setPreferredSize(new Dimension(300, 30));
        searchPanel.add(searchField);

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("🔍 재료나 요리를 검색해보세요")) {
                    searchField.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("🔍 재료나 요리를 검색해보세요");
                }
            }
        });

        searchField.addActionListener(e -> {
            String query = searchField.getText().trim().toLowerCase();
            filterRecipes(query);
        });

        mainContentPanel.add(searchPanel, BorderLayout.NORTH);
    }

    private void setupCategoryPanel() {
        categoryPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        categoryPanel.setBackground(Color.WHITE);
        categoryPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        String[] categories = {"한식", "중식", "양식", "일식", "기타"};
        ImageIcon[] categoryIcons = {
            new ImageIcon("path/to/korean_food_icon.png"),
            new ImageIcon("path/to/jjajangmyeon_icon.png"),
            new ImageIcon("path/to/western_food_icon.png"),
            new ImageIcon("path/to/japanese_food_icon.png"),
            new ImageIcon("path/to/other_food_icon.png")
        };

        for (int i = 0; i < categories.length; i++) {
            JButton categoryButton = new JButton(categories[i], categoryIcons[i]);
            categoryButton.setPreferredSize(new Dimension(100, 40));
            categoryButton.setBackground(Color.WHITE);
            categoryButton.setBorderPainted(false); // 버튼 테두리 제거
            categoryButton.setFocusPainted(false); // 버튼 포커스 제거
            categoryButton.setContentAreaFilled(true); // 버튼 배경 채우기
            categoryButton.setRolloverEnabled(true); // 롤오버 효과 설정

            // 카테고리 버튼 클릭 시 동작 추가
            int index = i;
            categoryButton.addActionListener(e -> loadRecommendedRecipes(categories[index]));

            categoryPanel.add(categoryButton);
        }

        mainContentPanel.add(categoryPanel, BorderLayout.CENTER);
    }

    private void setupRecipePanel() {
        recipePanel = new JPanel();
        recipePanel.setLayout(new BoxLayout(recipePanel, BoxLayout.Y_AXIS));
        recipePanel.setBackground(Color.WHITE);
        recipePanel.setBorder(BorderFactory.createTitledBorder("추천 레시피"));

        mainContentPanel.add(recipePanel, BorderLayout.SOUTH);
    }

    private void setupNavBarPanel() {
        navBarPanel = new JPanel(new GridLayout(1, 4));
        navBarPanel.setBackground(Color.WHITE);

        JButton homeButton = new JButton("🏠 홈");
        JButton favoriteButton = new JButton("⭐ 즐겨찾기");
        JButton addButton = new JButton("➕ 추가");
        JButton myPageButton = new JButton("👤 마이");

        // CookStoryApp3로 넘어가는 칸
        addButton.addActionListener(e -> new CookStoryApp2());

        homeButton.setPreferredSize(new Dimension(100, 40));
        favoriteButton.setPreferredSize(new Dimension(100, 40));
        addButton.setPreferredSize(new Dimension(100, 40));
        myPageButton.setPreferredSize(new Dimension(100, 40));

        homeButton.setBorderPainted(false); // 버튼 테두리 제거
        favoriteButton.setBorderPainted(false); // 버튼 테두리 제거
        addButton.setBorderPainted(false); // 버튼 테두리 제거
        myPageButton.setBorderPainted(false); // 버튼 테두리 제거

        homeButton.setBackground(Color.WHITE);
        favoriteButton.setBackground(Color.WHITE);
        addButton.setBackground(Color.WHITE);
        myPageButton.setBackground(Color.WHITE);

        homeButton.setContentAreaFilled(true);
        favoriteButton.setContentAreaFilled(true);
        addButton.setContentAreaFilled(true);
        myPageButton.setContentAreaFilled(true);

        Font font = new Font("SansSerif", Font.PLAIN, 12);
        homeButton.setFont(font);
        favoriteButton.setFont(font);
        addButton.setFont(font);
        myPageButton.setFont(font);

        homeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetUI();
            }
        });

        // 즐겨찾기 버튼에 액션 리스너 추가
        favoriteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                displayBookmarkedRecipes();
            }
        });

        navBarPanel.add(homeButton);
        navBarPanel.add(favoriteButton);
        navBarPanel.add(addButton);
        navBarPanel.add(myPageButton);
    }

    private void loadRecipesFromDatabase() {
        allRecipes = new ArrayList<>();
        String url = "jdbc:mysql://localhost:3306/cookingrecipe";
        String user = "root";
        String password = "@ookk1205";

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            String query = "SELECT * FROM recipelist";
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
                String name = resultSet.getString("recipename");
                String userName = resultSet.getString("user");
                String photo = resultSet.getString("photo");
                String type = resultSet.getString("type");
                String material = resultSet.getString("material");
                String description = resultSet.getString("description");
                int time = resultSet.getInt("time");
                int mark = resultSet.getInt("mark");

                Recipe recipe = new Recipe(name, userName, photo, type, material, description, time, mark);
                allRecipes.add(recipe);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void displayTopRatedRecipes() {
        recipePanel.removeAll();

        if (allRecipes.isEmpty()) {
            JLabel noResultsLabel = new JLabel("추천 레시피가 없습니다.");
            noResultsLabel.setForeground(Color.GRAY);
            noResultsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
            noResultsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            recipePanel.add(noResultsLabel);
        } else {
            Collections.sort(allRecipes, Comparator.comparingInt(Recipe::getMark).reversed()); // 평점 높은 순 정렬
            ArrayList<Recipe> topRatedRecipes = new ArrayList<>(allRecipes.subList(0, Math.min(5, allRecipes.size()))); // 상위 5개 레시피 선택
            Collections.shuffle(topRatedRecipes); // 랜덤하게 섞기

            for (Recipe recipe : topRatedRecipes) {
                JPanel recipeCard = new JPanel(new BorderLayout());
                recipeCard.setBackground(Color.WHITE);

                JLabel recipeTitle = new JLabel(recipe.getTitle() + "          ⏱️ " + recipe.getTime() + "분");
                JLabel recipeDescription = new JLabel(recipe.getDescription());
                recipeTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
                recipeDescription.setFont(new Font("SansSerif", Font.PLAIN, 10));

                JButton recipeButton = new JButton();
                recipeButton.setLayout(new BorderLayout());
                recipeButton.add(recipeTitle, BorderLayout.NORTH);
                recipeButton.add(recipeDescription, BorderLayout.SOUTH);

                recipeButton.setPreferredSize(new Dimension(350, 80)); // 추천 레시피 버튼 크기 유지
                recipeButton.setBackground(Color.WHITE); // 버튼 색상 설정
                recipeButton.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); // 버튼 테두리 설정
                recipeButton.setFocusPainted(false); // 버튼 포커스 제거
                recipeButton.setContentAreaFilled(true); // 버튼 배경 채우기
                recipeButton.setRolloverEnabled(true); // 롤오버 효과 설정
                // 버튼을 눌렀을 때 CookStoryApp2 창을 띄우는 기능 추가
                recipeButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        new CookStoryApp1(recipe.getPhoto(), recipe.getMark(), recipe.getMaterial(), recipe.getDescription(), recipe.getTitle(), recipe.getType());
                    }
                });

                recipePanel.add(recipeButton);
                recipePanel.add(Box.createVerticalStrut(5));
            }
        }

        recipePanel.revalidate();
        recipePanel.repaint();
    }

    // 카테고리 선택 시 해당 레시피를 표시하는 메서드
    private void loadRecommendedRecipes(String category) {
        recipePanel.removeAll();

        ArrayList<Recipe> filteredRecipes = new ArrayList<>();
        for (Recipe recipe : allRecipes) {
            if (recipe.getType().equals(category)) {
                filteredRecipes.add(recipe);
            }
        }

        if (filteredRecipes.isEmpty()) {
            JLabel noResultsLabel = new JLabel("추천 레시피가 없습니다.");
            noResultsLabel.setForeground(Color.GRAY);
            noResultsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
            noResultsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            recipePanel.add(noResultsLabel);
        } else {
            // 상위 5개의 레시피만 선택하도록 제한
            ArrayList<Recipe> topRecipes = new ArrayList<>(filteredRecipes.subList(0, Math.min(5, filteredRecipes.size())));

            for (Recipe recipe : topRecipes) {
                JPanel recipeCard = new JPanel(new BorderLayout());
                recipeCard.setBackground(Color.WHITE);

                JLabel recipeTitle = new JLabel(recipe.getTitle() + "          ⏱️ " + recipe.getTime() + "분");
                JLabel recipeDescription = new JLabel(recipe.getDescription());
                recipeTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
                recipeDescription.setFont(new Font("SansSerif", Font.PLAIN, 10));

                JButton recipeButton = new JButton();
                recipeButton.setLayout(new BorderLayout());
                recipeButton.add(recipeTitle, BorderLayout.NORTH);
                recipeButton.add(recipeDescription, BorderLayout.SOUTH);

                recipeButton.setPreferredSize(new Dimension(350, 80)); // 추천 레시피 버튼 크기 유지
                recipeButton.setBackground(Color.WHITE); // 버튼 색상 설정
                recipeButton.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); // 버튼 테두리 설정
                recipeButton.setFocusPainted(false); // 버튼 포커스 제거
                recipeButton.setContentAreaFilled(true); // 버튼 배경 채우기
                recipeButton.setRolloverEnabled(true); // 롤오버 효과 설정
                // 버튼을 눌렀을 때 CookStoryApp2 창을 띄우는 기능 추가
                recipeButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        new CookStoryApp1(recipe.getPhoto(), recipe.getMark(), recipe.getMaterial(), recipe.getDescription(), recipe.getTitle(), recipe.getType());
                    }
                });

                recipePanel.add(recipeButton);
                recipePanel.add(Box.createVerticalStrut(5));
            }
        }

        recipePanel.revalidate();
        recipePanel.repaint();
    }

    // 즐겨찾기 레시피 불러오기
    private ArrayList<Recipe> loadBookmarkedRecipesFromDatabase() {
        ArrayList<Recipe> bookmarkedRecipes = new ArrayList<>();
        String url = "jdbc:mysql://localhost:3306/bookmark";
        String user = "root";
        String password = "@ookk1205";

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            String query = "SELECT recipename FROM yo8822";
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
                String name = resultSet.getString("recipename");

                // mainhome의 allRecipes 리스트에서 이름으로 레시피 찾기
                for (Recipe recipe : allRecipes) {
                    if (recipe.getTitle().equals(name)) {
                        bookmarkedRecipes.add(recipe);
                        break;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookmarkedRecipes;
    }

    // 즐겨찾기 레시피를 표시하는 메서드
    private void displayBookmarkedRecipes() {
        resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBackground(Color.WHITE);
        resultPanel.setBorder(BorderFactory.createTitledBorder("즐겨찾기 레시피"));

        scrollPane = new JScrollPane(resultPanel); // JScrollPane 추가
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setPreferredSize(new Dimension(380, 450));

        mainContentPanel.remove(categoryPanel);
        mainContentPanel.remove(recipePanel);
        mainContentPanel.add(scrollPane, BorderLayout.CENTER);

        ArrayList<Recipe> bookmarkedRecipes = loadBookmarkedRecipesFromDatabase();
        displayResults(bookmarkedRecipes);

        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    private void filterRecipes(String query) {
        ArrayList<Recipe> filteredRecipes = new ArrayList<>();
        for (Recipe recipe : allRecipes) {
            if (recipe.getTitle().toLowerCase().contains(query.toLowerCase())) { // 대소문자 구분 없이 검색
                filteredRecipes.add(recipe);
            }
        }

        // 검색 결과 패널 설정
        if (resultPanel != null) {
            mainContentPanel.remove(resultPanel);
        }
       
        resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBackground(Color.WHITE);
        resultPanel.setBorder(BorderFactory.createTitledBorder("검색 결과"));

        scrollPane = new JScrollPane(resultPanel); // JScrollPane 추가
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setPreferredSize(new Dimension(380, 450));

        mainContentPanel.remove(categoryPanel);
        mainContentPanel.remove(recipePanel);
        mainContentPanel.add(scrollPane, BorderLayout.CENTER);

        displayResults(filteredRecipes);

        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    private void displayResults(ArrayList<Recipe> recipes) {
        resultPanel.removeAll();

        if (recipes.isEmpty()) {
            JLabel noResultsLabel = new JLabel("검색 결과가 없습니다.");
            noResultsLabel.setForeground(Color.GRAY);
            noResultsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
            noResultsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            resultPanel.add(noResultsLabel);
        } else {
            for (Recipe recipe : recipes) {
                JPanel recipeCard = new JPanel(new BorderLayout());
                recipeCard.setBackground(Color.WHITE);

                JLabel recipeTitle = new JLabel(recipe.getTitle() + "          ⏱️ " + recipe.getTime() + "분");
                JLabel recipeDescription = new JLabel(recipe.getDescription());
                recipeTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
                recipeDescription.setFont(new Font("SansSerif", Font.PLAIN, 10));

                JButton recipeButton = new JButton();
                recipeButton.setLayout(new BorderLayout());
                recipeButton.add(recipeTitle, BorderLayout.NORTH);
                recipeButton.add(recipeDescription, BorderLayout.SOUTH);

                recipeButton.setPreferredSize(new Dimension(300, 40)); // 검색 결과 버튼 크기 설정
                recipeButton.setBackground(Color.WHITE); // 버튼 색상 설정
                recipeButton.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); // 버튼 테두리 설정
                recipeButton.setFocusPainted(false); // 버튼 포커스 제거
                recipeButton.setContentAreaFilled(true); // 버튼 배경 채우기
                recipeButton.setRolloverEnabled(true); // 롤오버 효과 설정

                // 버튼을 눌렀을 때 CookStoryApp2 창을 띄우는 기능 추가
                recipeButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        new CookStoryApp1(recipe.getPhoto(), recipe.getMark(), recipe.getMaterial(), recipe.getDescription(), recipe.getTitle(), recipe.getType());
                    }
                });

                resultPanel.add(recipeButton);
                resultPanel.add(Box.createVerticalStrut(5));
            }
        }

        resultPanel.revalidate();
        resultPanel.repaint();
    }

    private void resetUI() {
        searchField.setText("🔍 재료나 요리를 검색해보세요");

        loadRecipesFromDatabase(); // 최신 데이터 로드

        if (!mainContentPanel.isAncestorOf(categoryPanel)) {
            mainContentPanel.add(categoryPanel, BorderLayout.CENTER);
        }
        if (!mainContentPanel.isAncestorOf(recipePanel)) {
            mainContentPanel.add(recipePanel, BorderLayout.SOUTH);
        }
        if (mainContentPanel.isAncestorOf(scrollPane)) {
            mainContentPanel.remove(scrollPane);
        }
        if (mainContentPanel.isAncestorOf(resultPanel)) {
            mainContentPanel.remove(resultPanel);
        }

        displayTopRatedRecipes(); // 추천 레시피 표시

        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            home app = new home();
            app.setVisible(true);
        });
    }

    class Recipe {
        private String title;
        private String user;
        private String photo;
        private String type;
        private String material;
        private String description;
        private int time;
        private int mark;

        public Recipe(String title, String user, String photo, String type, String material, String description, int time, int mark) {
            this.title = title;
            this.user = user;
            this.photo = photo;
            this.type = type;
            this.material = material;
            this.description = description;
            this.time = time;
            this.mark = mark;
        }

        public String getTitle() {
            return title;
        }

        public String getUser() {
            return user;
        }

        public String getPhoto() {
            return photo;
        }

        public String getType() {
            return type;
        }

        public String getMaterial() {
            return material;
        }

        public String getDescription() {
            return description;
        }

        public int getTime() {
            return time;
        }

        public int getMark() {
            return mark;
        }
    }
}