import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FinalChatBot extends JFrame {
    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;
    private String botName;
    private String username;
    private String botAvatar;
    private Connection conn;

    public FinalChatBot(String username, String botName, String botAvatar) {
        this.username = username;
        this.botName = botName;
        this.botAvatar = botAvatar;

        setTitle("Chat with " + botName);
        setSize(520, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // DB setup
        setupDatabase();
        saveUser(username, botName, botAvatar);

        // Chat area
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        scrollPane = new JScrollPane(chatPanel);
        add(scrollPane, BorderLayout.CENTER);

        // Input area
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        sendButton = new JButton("Send");
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        // Load old chat history
        loadChatHistory();

        // Greeting if first time
        if (isFirstTimeUser()) {
            addBotMessage("Hello, " + username + "! I’m " + botName + " " + botAvatar + ". How can I help you today?");
        }

        // Actions
        ActionListener sendAction = e -> {
            String userInput = inputField.getText().trim();
            if (!userInput.isEmpty()) {
                addUserMessage(userInput);
                saveMessage(username, userInput);
                processInput(userInput.toLowerCase());
                inputField.setText("");
            }
        };
        sendButton.addActionListener(sendAction);
        inputField.addActionListener(sendAction);

        setVisible(true);
    }

    // ---------------- DB FUNCTIONS ----------------

    private void setupDatabase() {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:chatbot.db");
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY, username TEXT, bot_name TEXT, bot_avatar TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS messages (id INTEGER PRIMARY KEY AUTOINCREMENT, sender TEXT, message TEXT, timestamp TEXT)");
            stmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveUser(String username, String botName, String avatar) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM users");
            ps.executeUpdate();
            ps.close();

            ps = conn.prepareStatement("INSERT INTO users (username, bot_name, bot_avatar) VALUES (?, ?, ?)");
            ps.setString(1, username);
            ps.setString(2, botName);
            ps.setString(3, avatar);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveMessage(String sender, String message) {
        try {
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            PreparedStatement ps = conn.prepareStatement("INSERT INTO messages (sender, message, timestamp) VALUES (?, ?, ?)");
            ps.setString(1, sender);
            ps.setString(2, message);
            ps.setString(3, time);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadChatHistory() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT sender, message FROM messages");

            while (rs.next()) {
                String sender = rs.getString("sender");
                String msg = rs.getString("message");
                if (sender.equals(username)) {
                    addUserMessage(msg);
                } else {
                    addBotMessage(msg);
                }
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isFirstTimeUser() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM messages");
            int count = rs.getInt("count");
            rs.close();
            stmt.close();
            return count == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    // ---------------- CHAT UI ----------------

    private void addUserMessage(String message) {
        addMessage(message, "🙋", new Color(179, 229, 252), BorderLayout.EAST);
    }

    private void addBotMessage(String message) {
        addMessage(message, botAvatar, new Color(220, 248, 198), BorderLayout.WEST);
        saveMessage(botName, message);
    }

    private void addMessage(String message, String avatar, Color bubbleColor, String align) {
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBorder(new EmptyBorder(5, 10, 5, 10));

        JLabel textLabel = new JLabel("<html><p style='width:200px;'>" + message + "</p></html>");
        textLabel.setOpaque(true);
        textLabel.setBackground(bubbleColor);
        textLabel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel avatarLabel = new JLabel(avatar);

        if (align.equals(BorderLayout.EAST)) {
            messagePanel.add(textLabel, BorderLayout.EAST);
            messagePanel.add(avatarLabel, BorderLayout.WEST);
        } else {
            messagePanel.add(avatarLabel, BorderLayout.WEST);
            messagePanel.add(textLabel, BorderLayout.CENTER);
        }

        chatPanel.add(messagePanel);
        chatPanel.revalidate();
        JScrollBar vertical = scrollPane.getVerticalScrollBar();
        vertical.setValue(vertical.getMaximum());
    }

    // ---------------- BOT LOGIC ----------------

    private void processInput(String input) {
        input = input.toLowerCase();

        if (input.contains("hi") || input.contains("hello") || input.contains("hey")) {
            addBotMessage("Hey " + username + "! 👋 How’s everything going?");
        } 
        else if (input.contains("how are you")) {
            addBotMessage("I’m feeling great and fully charged ⚡! How about you, " + username + "?");
        } 
        else if (input.contains("your name") || input.contains("who are you")) {
            addBotMessage("I’m " + botName + " " + botAvatar + ", your friendly chat assistant!");
        } 
        else if (input.contains("my name")) {
            addBotMessage("You’re " + username + "! Don’t think I could ever forget that 😊");
        } 
        else if (input.contains("time")) {
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            addBotMessage("The current time is " + time);
        } 
        else if (input.contains("date") || input.contains("day")) {
            String date = new SimpleDateFormat("EEEE, dd MMM yyyy").format(new Date());
            addBotMessage("Today’s date is " + date);
        } 
        else if (input.contains("bye") || input.contains("exit") || input.contains("goodbye")) {
            addBotMessage("Goodbye, " + username + "! Talk to you soon 👋");
            inputField.setEditable(false);
            sendButton.setEnabled(false);
        } 
        else if (input.contains("joke")) {
            String[] jokes = {
                "Why don’t robots ever get tired? Because they recharge their batteries! 🤖⚡",
                "What do you call a fish wearing a bowtie? Sofishticated 🐟🎩",
                "Why did the computer show up late to work? It had a hard drive 😆"
            };
            addBotMessage(jokes[(int)(Math.random() * jokes.length)]);
        }
        else if (input.contains("weather")) {
            addBotMessage("I can’t check live weather yet 🌦, but I hope it’s sunny where you are!");
        }
        else if (input.contains("help") || input.contains("can you do")) {
            addBotMessage("I can chat with you, tell jokes, give time/date, share quotes, and more! Try asking me something like 'tell me a quote' or 'motivate me'. 💬");
        }
        else if (input.contains("quote") || input.contains("motivate")) {
            String[] quotes = {
                "Believe in yourself and all that you are. 🌟",
                "Don’t watch the clock; do what it does — keep going. ⏰",
                "Dream big, work hard, and stay humble 💪"
            };
            addBotMessage(quotes[(int)(Math.random() * quotes.length)]);
        }
        else if (input.contains("fact")) {
            String[] facts = {
                "Did you know? The human brain generates about 20 watts of power — enough to power a light bulb! 💡",
                "A day on Venus is longer than a year on Venus 🌌",
                "Octopuses have three hearts ❤❤❤"
            };
            addBotMessage(facts[(int)(Math.random() * facts.length)]);
        }
        else if (input.contains("love")) {
            addBotMessage("Love is a beautiful thing, " + username + "! ❤ Who’s the lucky one? 😉");
        }
        else if (input.contains("age")) {
            addBotMessage("I don’t age like humans, but I was created to be timeless 😎");
        }
        else if (input.contains("thank")) {
            addBotMessage("You’re always welcome, " + username + "! 😊");
        }
        else if (input.contains("haha") || input.contains("lol")) {
            addBotMessage("Haha 😄 Glad you liked it!");
        }
        else if (input.contains("bored")) {
            addBotMessage("Bored? Let’s fix that! Want to hear a joke or a fun fact?");
        }
        else if (input.contains("good morning")) {
            addBotMessage("Good morning, sunshine ☀! Hope your day starts great!");
        }
        else if (input.contains("good night")) {
            addBotMessage("Good night, " + username + " 🌙 Sweet dreams!");
        }
        else if (input.contains("who made you") || input.contains("creator")) {
            addBotMessage("I was created by a human with a curious mind 🧠 — just like you!");
        }
        else if (input.contains("clear chat")) {
            try {
                Statement stmt = conn.createStatement();
                stmt.execute("DELETE FROM messages");
                stmt.close();
                chatPanel.removeAll();
                chatPanel.revalidate();
                chatPanel.repaint();
                addBotMessage("Chat history cleared 🧹");
            } catch (Exception e) {
                addBotMessage("Oops! Couldn’t clear chat history 😅");
            }
        }
        else {
            addBotMessage("Hmm 🤔 I’m not sure about that, " + username + ". Maybe try asking something else?");
        }
    }

    // ---------------- MAIN ----------------

    public static void main(String[] args) {
        String username = null;
        String botName = null;
        String botAvatar = "🤖"; // default

        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:chatbot.db");
            Statement stmt = conn.createStatement();

            // Check if user info exists
            ResultSet rs = stmt.executeQuery("SELECT username, bot_name, bot_avatar FROM users LIMIT 1");
            if (rs.next()) {
                username = rs.getString("username");
                botName = rs.getString("bot_name");
                botAvatar = rs.getString("bot_avatar");
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // If first time, ask details
        if (username == null || botName == null) {
            username = JOptionPane.showInputDialog(null, "Enter your name:");
            if (username == null || username.trim().isEmpty()) username = "User";

            botName = JOptionPane.showInputDialog(null, "Give your chatbot a name:");
            if (botName == null || botName.trim().isEmpty()) botName = "Buddy";

            botAvatar = JOptionPane.showInputDialog(null, "Choose an avatar for your bot (🤖 🐱 🐼 👽):");
            if (botAvatar == null || botAvatar.trim().isEmpty()) botAvatar = "🤖";
        }

        String finalUsername = username;
        String finalBotName = botName;
        String finalBotAvatar = botAvatar;

        SwingUtilities.invokeLater(() -> new FinalChatBot(finalUsername, finalBotName, finalBotAvatar));
    }
}