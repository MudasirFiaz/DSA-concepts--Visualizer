import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.DefaultHighlighter;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * DSA Visualizer - Trees, Queues, and Graphs (Ultimate Resizable Edition)
 *
 * Features:
 * 1. Fully Resizable Frames (JSplitPanes with One-Touch Expand)
 * 2. Time-Travel Playback (Play, Pause, Prev, Next)
 * 3. Synchronized Code Viewers
 * 4. Plain English Step Explanations
 * 5. Perfected Recursive Execution Tracing
 *
 * How to run:
 *   javac DSAVisualizerApp.java
 *   java DSAVisualizerApp
 */
public class DSAVisualizerApp extends JFrame {

    public DSAVisualizerApp() {
        super("DSA Visualizer - Trees, Queues, and Graphs");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 15f));
        tabs.addTab("Trees (BST / AVL)", new TreeModulePanel());
        tabs.addTab("Queues", new QueueModulePanel());
        tabs.addTab("Graphs", new GraphModulePanel());

        add(tabs, BorderLayout.CENTER);

        setSize(1350, 950);
        setMinimumSize(new Dimension(1100, 800));
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            DSAVisualizerApp app = new DSAVisualizerApp();
            app.setVisible(true);
        });
    }
}

// =====================================================================
// MODULE 1: TREES (BST / AVL)
// =====================================================================
class TreeModulePanel extends JPanel {

    private static final int NODE_RADIUS = 20;
    private static final int H_GAP = 55;
    private static final int V_GAP = 75;

    private static final Color COLOR_NORMAL = new Color(0xAE, 0xD6, 0xF1);
    private static final Color COLOR_VISITING = new Color(0xF5, 0xB0, 0x41);
    private static final Color COLOR_PATH = new Color(0xD6, 0xEA, 0xF8);
    private static final Color COLOR_FOUND = new Color(0x58, 0xD6, 0x8D);
    private static final Color COLOR_NOT_FOUND = new Color(0xEC, 0x70, 0x63);
    private static final Color COLOR_NEW = new Color(0x82, 0xE0, 0xAA);
    private static final Color COLOR_BORDER = new Color(0x2E, 0x40, 0x53);

    private Node root;
    private String mode = "BST";
    private int xCounter;

    private javax.swing.Timer animTimer;
    private List<TreeSnapshot> snapshots = new ArrayList<>();
    private int currentStep = 0;

    private JTextField valueField;
    private JComboBox<String> traversalCombo;
    private JRadioButton bstRadio;
    private JRadioButton avlRadio;
    private JTextArea logArea;
    private JTextArea explanationArea;
    private JTextPane codeViewer;
    private DefaultHighlighter highlighter;
    private DefaultHighlighter.DefaultHighlightPainter highlightPainter;
    private JLabel stepLabel;
    private TreeCanvas canvas;

    private String[] currentCodeArray = new String[0];

    private class TreeSnapshot {
        Node rootSnapshot;
        int codeLine;
        String logMsg;
        String explanation;

        TreeSnapshot(Node root, int line, String log, String exp) {
            this.rootSnapshot = deepCopy(root);
            this.codeLine = line;
            this.logMsg = log;
            this.explanation = exp;
        }
    }

    private Node deepCopy(Node n) {
        if (n == null) return null;
        Node copy = new Node(n.value);
        copy.x = n.x;
        copy.y = n.y;
        copy.state = n.state;
        copy.height = n.height;
        copy.left = deepCopy(n.left);
        copy.right = deepCopy(n.right);
        return copy;
    }

    private final String[] SEARCH_CODE = {
        "Node curr = root;",
        "while (curr != null) {",
        "    if (val == curr.value) return curr;",
        "    if (val < curr.value) curr = curr.left;",
        "    else curr = curr.right;",
        "}",
        "return null; // Not found"
    };

    private final String[] INSERT_CODE = {
        "Node insert(Node node, int val) {",
        "    if (node == null) return new Node(val);",
        "    if (val < node.value)",
        "        node.left = insert(node.left, val);",
        "    else if (val > node.value)",
        "        node.right = insert(node.right, val);",
        "    return node;",
        "}"
    };

    private final String[] INORDER_CODE = {
        "void inorder(Node node) {",
        "    if (node == null) return;",
        "    inorder(node.left);",
        "    visit(node);",
        "    inorder(node.right);",
        "}"
    };

    private final String[] PREORDER_CODE = {
        "void preorder(Node node) {",
        "    if (node == null) return;",
        "    visit(node);",
        "    preorder(node.left);",
        "    preorder(node.right);",
        "}"
    };

    private final String[] POSTORDER_CODE = {
        "void postorder(Node node) {",
        "    if (node == null) return;",
        "    postorder(node.left);",
        "    postorder(node.right);",
        "    visit(node);",
        "}"
    };

    private enum NodeState { NORMAL, VISITING, PATH, FOUND, NOT_FOUND, NEW }

    private static class Node {
        int value, height, x, y;
        Node left, right;
        NodeState state;

        Node(int value) {
            this.value = value;
            this.height = 1;
            this.state = NodeState.NORMAL;
        }
    }

    public TreeModulePanel() {
        setLayout(new BorderLayout());

        canvas = new TreeCanvas();
        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.setBorder(new TitledBorder("Tree Canvas"));
        canvasScroll.setMinimumSize(new Dimension(200, 200));

        codeViewer = new JTextPane();
        codeViewer.setEditable(false);
        codeViewer.setFont(new Font("Monospaced", Font.BOLD, 15));
        codeViewer.setBackground(new Color(250, 250, 250));
        codeViewer.setMargin(new Insets(10, 10, 10, 10));

        highlighter = new DefaultHighlighter();
        highlightPainter = new DefaultHighlighter.DefaultHighlightPainter(new Color(0xFF, 0xE0, 0x66));
        codeViewer.setHighlighter(highlighter);

        JScrollPane codeScroll = new JScrollPane(codeViewer);
        codeScroll.setBorder(new TitledBorder("Java Algorithm Viewer"));
        codeScroll.setMinimumSize(new Dimension(150, 100));

        explanationArea = new JTextArea();
        explanationArea.setEditable(false);
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        explanationArea.setMargin(new Insets(10, 10, 10, 10));
        explanationArea.setBackground(new Color(240, 248, 255));

        JScrollPane expScroll = new JScrollPane(explanationArea);
        expScroll.setBorder(new TitledBorder("Step Explanation"));
        expScroll.setMinimumSize(new Dimension(150, 50));

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, codeScroll, expScroll);
        rightSplit.setResizeWeight(0.6);
        rightSplit.setContinuousLayout(true);
        rightSplit.setOneTouchExpandable(true);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, canvasScroll, rightSplit);
        centerSplit.setResizeWeight(0.65);
        centerSplit.setContinuousLayout(true);
        centerSplit.setOneTouchExpandable(true);

        JPanel bottomPanel = buildBottomPanel();
        bottomPanel.setMinimumSize(new Dimension(200, 100));

        JSplitPane mainVerticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, centerSplit, bottomPanel);
        mainVerticalSplit.setResizeWeight(0.75);
        mainVerticalSplit.setContinuousLayout(true);
        mainVerticalSplit.setOneTouchExpandable(true);
        mainVerticalSplit.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        add(buildControlPanel(), BorderLayout.NORTH);
        add(mainVerticalSplit, BorderLayout.CENTER);
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBorder(new EmptyBorder(6, 10, 6, 10));

        panel.add(new JLabel("Value:"));
        valueField = new JTextField(6);
        panel.add(valueField);

        JButton insertBtn = new JButton("Insert");
        JButton searchBtn = new JButton("Search");
        JButton deleteBtn = new JButton("Delete Instant");
        panel.add(insertBtn);
        panel.add(searchBtn);
        panel.add(deleteBtn);
        panel.add(new JSeparator(SwingConstants.VERTICAL));

        bstRadio = new JRadioButton("BST", true);
        avlRadio = new JRadioButton("AVL");
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(bstRadio);
        modeGroup.add(avlRadio);
        panel.add(bstRadio);
        panel.add(avlRadio);
        panel.add(new JSeparator(SwingConstants.VERTICAL));

        traversalCombo = new JComboBox<>(new String[]{"Inorder", "Preorder", "Postorder"});
        JButton traverseBtn = new JButton("Traverse");
        panel.add(new JLabel("Traversal:"));
        panel.add(traversalCombo);
        panel.add(traverseBtn);
        panel.add(new JSeparator(SwingConstants.VERTICAL));

        JButton randomBtn = new JButton("Random Tree");
        JButton clearBtn = new JButton("Clear");
        panel.add(randomBtn);
        panel.add(clearBtn);

        insertBtn.addActionListener(e -> handleInsert());
        valueField.addActionListener(e -> handleInsert());
        deleteBtn.addActionListener(e -> handleDelete());
        searchBtn.addActionListener(e -> handleSearch());
        traverseBtn.addActionListener(e -> handleTraverse());
        randomBtn.addActionListener(e -> handleRandomTree());
        clearBtn.addActionListener(e -> handleClear());

        ActionListener modeSwitch = e -> {
            if (!bstRadio.isSelected() && !avlRadio.isSelected()) return;
            mode = bstRadio.isSelected() ? "BST" : "AVL";
            handleClear();
        };
        bstRadio.addActionListener(modeSwitch);
        avlRadio.addActionListener(modeSwitch);

        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(new EmptyBorder(5, 10, 5, 10));

        JPanel playbackPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnFirst = new JButton("|<< First");
        JButton btnPrev = new JButton("< Prev");
        JButton btnPause = new JButton("|| Pause");
        JButton btnPlay = new JButton("Play >");
        JButton btnNext = new JButton("Next >");
        JButton btnLast = new JButton("Last >>|");

        stepLabel = new JLabel("Step: 0 / 0");
        stepLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        playbackPanel.add(btnFirst);
        playbackPanel.add(btnPrev);
        playbackPanel.add(btnPause);
        playbackPanel.add(btnPlay);
        playbackPanel.add(btnNext);
        playbackPanel.add(btnLast);
        playbackPanel.add(Box.createHorizontalStrut(20));
        playbackPanel.add(stepLabel);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        logArea.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(new TitledBorder("Execution Log"));

        JLabel legend = new JLabel(
            "<html><b>Legend:</b> " +
            "<font color='#1B6FA8'>&#9679;</font> Node&nbsp;&nbsp;" +
            "<font color='#C87F00'>&#9679;</font> Visiting/Comparing&nbsp;&nbsp;" +
            "<font color='#2E9A5C'>&#9679;</font> Found/Inserted&nbsp;&nbsp;" +
            "<font color='#C0392B'>&#9679;</font> Not Found</html>"
        );
        legend.setFont(legend.getFont().deriveFont(Font.PLAIN, 15f));
        legend.setBorder(new EmptyBorder(5, 5, 0, 5));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(playbackPanel, BorderLayout.NORTH);
        centerPanel.add(logScroll, BorderLayout.CENTER);

        outer.add(centerPanel, BorderLayout.CENTER);
        outer.add(legend, BorderLayout.SOUTH);

        // Timer reduced to 1000ms for readable speed
        animTimer = new javax.swing.Timer(1000, e -> {
            if (currentStep < snapshots.size() - 1) {
                currentStep++;
                renderStep();
            } else {
                animTimer.stop();
            }
        });

        btnFirst.addActionListener(e -> { animTimer.stop(); currentStep = 0; renderStep(); });
        btnPrev.addActionListener(e -> { animTimer.stop(); if (currentStep > 0) { currentStep--; renderStep(); } });
        btnPause.addActionListener(e -> animTimer.stop());
        btnPlay.addActionListener(e -> { if (currentStep == snapshots.size() - 1) currentStep = 0; animTimer.start(); });
        btnNext.addActionListener(e -> { animTimer.stop(); if (currentStep < snapshots.size() - 1) { currentStep++; renderStep(); } });
        btnLast.addActionListener(e -> { animTimer.stop(); currentStep = Math.max(0, snapshots.size() - 1); renderStep(); });

        appendLog("Tree module ready. Insert values to begin.");
        return outer;
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("> " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void loadCode(String[] codeLines) {
        currentCodeArray = codeLines;
        StringBuilder sb = new StringBuilder();
        for (String line : codeLines) {
            sb.append(line).append("\n");
        }
        codeViewer.setText(sb.toString());
        highlighter.removeAllHighlights();
    }

    private void renderStep() {
        if (snapshots.isEmpty()) return;

        TreeSnapshot snap = snapshots.get(currentStep);
        canvas.setDrawRoot(snap.rootSnapshot);
        canvas.repaint();
        stepLabel.setText("Step: " + (currentStep + 1) + " / " + snapshots.size());
        explanationArea.setText(snap.explanation);

        highlighter.removeAllHighlights();
        if (snap.codeLine < 0 || snap.codeLine >= currentCodeArray.length) return;

        try {
            int startOffset = 0;
            for (int i = 0; i < snap.codeLine; i++) {
                startOffset += currentCodeArray[i].length() + 1;
            }
            highlighter.addHighlight(startOffset, startOffset + currentCodeArray[snap.codeLine].length(), highlightPainter);
        } catch (Exception ex) { }
    }

    private void startPlayback() {
        currentStep = 0;
        renderStep();
        animTimer.start();
    }

    private void takeSnapshot(int line, String log, String exp) {
        snapshots.add(new TreeSnapshot(root, line, log, exp));
    }

    private Integer parseInput() {
        String text = valueField.getText().trim();
        if (text.isEmpty()) return null;
        try {
            int val = Integer.parseInt(text);
            valueField.setText("");
            return val;
        } catch (NumberFormatException ex) {
            appendLog("Invalid number.");
            return null;
        }
    }

    private void handleSearch() {
        Integer val = parseInput();
        if (val == null) return;

        animTimer.stop();
        snapshots.clear();
        resetStates(root);
        loadCode(SEARCH_CODE);
        appendLog("--- Search for " + val + " ---");

        takeSnapshot(0, "Init search", "We start our search at the root of the tree.");
        Node curr = root;

        while (curr != null) {
            curr.state = NodeState.VISITING;
            takeSnapshot(1, "Loop condition", "Check if current node is valid. It is, so we proceed.");
            takeSnapshot(2, "Compare equal", "Check if " + val + " matches the current node's value (" + curr.value + ").");

            if (val == curr.value) {
                curr.state = NodeState.FOUND;
                takeSnapshot(2, "Found!", "We found the exact value we were looking for! Returning the node.");
                break;
            }

            takeSnapshot(3, "Compare less", "It doesn't match. Is " + val + " smaller than " + curr.value + "?");
            if (val < curr.value) {
                curr.state = NodeState.PATH;
                takeSnapshot(3, "Go left", "Yes, it is smaller. Because this is a Binary Search Tree, we move to the left child.");
                curr = curr.left;
            } else {
                curr.state = NodeState.PATH;
                takeSnapshot(4, "Go right", "No, it is strictly greater. We move to the right child.");
                curr = curr.right;
            }
        }

        if (curr == null) {
            takeSnapshot(1, "Loop condition", "Check if current node is valid. It is null.");
            takeSnapshot(6, "Not found", "We reached a dead end (null). The value does not exist in this tree.");
        }

        startPlayback();
    }

    private void handleInsert() {
        Integer val = parseInput();
        if (val == null) return;

        animTimer.stop();
        snapshots.clear();
        resetStates(root);
        loadCode(INSERT_CODE);
        appendLog("--- Insert " + val + " ---");

        // Correctly record the recursive insertion trace
        recordInsert(root, val);

        // Hard apply structure change instantly behind the scenes for future states
        if (mode.equals("BST")) {
            root = insertBST(root, val);
        } else {
            root = insertAVL(root, val);
        }

        positionTree();
        resetStates(root);
        Node inserted = find(root, val);
        if (inserted != null) inserted.state = NodeState.NEW;

        takeSnapshot(6, "Insert complete", "The structure has been updated. If this was an AVL tree, rotations may have occurred to keep it balanced.");
        startPlayback();
    }

    private void recordInsert(Node n, int val) {
        takeSnapshot(0, "Start insert", "Calling insert(" + (n == null ? "null" : n.value) + ", " + val + ")");
        takeSnapshot(1, "Check null", "Check if the current node is null.");

        if (n == null) {
            takeSnapshot(1, "Create node", "The spot is empty! We create and return the new Node(" + val + ").");
            return;
        }

        n.state = NodeState.VISITING;
        takeSnapshot(2, "Compare <", "Is " + val + " < " + n.value + "?");

        if (val < n.value) {
            n.state = NodeState.PATH;
            takeSnapshot(3, "Recurse left", "Yes, moving left. We recursively call insert on the left child.");
            recordInsert(n.left, val);
        } else {
            takeSnapshot(4, "Compare >", "Is " + val + " > " + n.value + "?");
            if (val > n.value) {
                n.state = NodeState.PATH;
                takeSnapshot(5, "Recurse right", "Yes, moving right. We recursively call insert on the right child.");
                recordInsert(n.right, val);
            } else {
                takeSnapshot(6, "Duplicate", "The value matches the current node. We ignore duplicates and return the node.");
                return;
            }
        }

        n.state = NodeState.VISITING;
        takeSnapshot(6, "Return node", "We return the current node (" + n.value + ") back up the recursive call stack.");
        n.state = NodeState.PATH;
    }

    private void handleDelete() {
        Integer val = parseInput();
        if (val == null) return;

        animTimer.stop();
        if (mode.equals("BST")) {
            root = deleteBST(root, val);
        } else {
            root = deleteAVL(root, val);
        }

        positionTree();
        resetStates(root);
        canvas.setDrawRoot(root);
        canvas.repaint();
        appendLog("Deleted " + val + " instantly.");
    }

    private void handleTraverse() {
        if (root == null) return;

        animTimer.stop();
        snapshots.clear();
        String type = (String) traversalCombo.getSelectedItem();
        resetStates(root);

        appendLog("--- Starting " + type + " Traversal ---");

        if ("Inorder".equals(type)) {
            loadCode(INORDER_CODE);
            recordInorder(root);
        } else if ("Preorder".equals(type)) {
            loadCode(PREORDER_CODE);
            recordPreorder(root);
        } else {
            loadCode(POSTORDER_CODE);
            recordPostorder(root);
        }

        startPlayback();
    }

    private void recordInorder(Node n) {
        takeSnapshot(0, "inorder()", "inorder(" + (n == null ? "null" : n.value) + ")");
        takeSnapshot(1, "Check null", "if (node == null) return;");
        if (n == null) return;

        n.state = NodeState.VISITING;
        takeSnapshot(2, "Recurse left", "inorder(node.left);  // Exploring left subtree.");
        recordInorder(n.left);

        n.state = NodeState.FOUND;
        takeSnapshot(3, "Visit node", "visit(" + n.value + ");  // Process the current node.");

        n.state = NodeState.VISITING;
        takeSnapshot(4, "Recurse right", "inorder(node.right);  // Exploring right subtree.");
        recordInorder(n.right);

        n.state = NodeState.NORMAL;
        takeSnapshot(5, "Return", "End of inorder(" + n.value + ") call.");
    }

    private void recordPreorder(Node n) {
        takeSnapshot(0, "preorder()", "preorder(" + (n == null ? "null" : n.value) + ")");
        takeSnapshot(1, "Check null", "if (node == null) return;");
        if (n == null) return;

        n.state = NodeState.FOUND;
        takeSnapshot(2, "Visit node", "visit(" + n.value + ");  // Process the current node first.");

        n.state = NodeState.VISITING;
        takeSnapshot(3, "Recurse left", "preorder(node.left);  // Exploring left subtree.");
        recordPreorder(n.left);

        n.state = NodeState.VISITING;
        takeSnapshot(4, "Recurse right", "preorder(node.right);  // Exploring right subtree.");
        recordPreorder(n.right);

        n.state = NodeState.NORMAL;
        takeSnapshot(5, "Return", "End of preorder(" + n.value + ") call.");
    }

    private void recordPostorder(Node n) {
        takeSnapshot(0, "postorder()", "postorder(" + (n == null ? "null" : n.value) + ")");
        takeSnapshot(1, "Check null", "if (node == null) return;");
        if (n == null) return;

        n.state = NodeState.VISITING;
        takeSnapshot(2, "Recurse left", "postorder(node.left);  // Exploring left subtree.");
        recordPostorder(n.left);

        n.state = NodeState.VISITING;
        takeSnapshot(3, "Recurse right", "postorder(node.right);  // Exploring right subtree.");
        recordPostorder(n.right);

        n.state = NodeState.FOUND;
        takeSnapshot(4, "Visit node", "visit(" + n.value + ");  // Process the current node last.");

        n.state = NodeState.NORMAL;
        takeSnapshot(5, "Return", "End of postorder(" + n.value + ") call.");
    }

    private void handleRandomTree() {
        animTimer.stop();
        root = null;
        Random rnd = new Random();
        Set<Integer> used = new HashSet<>();

        while (used.size() < 7) {
            int v = rnd.nextInt(90) + 10;
            if (used.add(v)) {
                if (mode.equals("BST")) {
                    root = insertBST(root, v);
                } else {
                    root = insertAVL(root, v);
                }
            }
        }

        positionTree();
        resetStates(root);
        canvas.setDrawRoot(root);
        canvas.repaint();
        appendLog("Generated random " + mode + " tree.");
    }

    private void handleClear() {
        animTimer.stop();
        root = null;
        positionTree();
        canvas.setDrawRoot(null);
        canvas.repaint();
        appendLog("Tree cleared.");
    }

    // Core Tree Logic (Background math)
    private Node insertBST(Node node, int value) {
        if (node == null) return new Node(value);
        if (value < node.value) node.left = insertBST(node.left, value);
        else if (value > node.value) node.right = insertBST(node.right, value);
        return node;
    }

    private Node deleteBST(Node node, int value) {
        if (node == null) return null;
        if (value < node.value) node.left = deleteBST(node.left, value);
        else if (value > node.value) node.right = deleteBST(node.right, value);
        else {
            if (node.left == null) return node.right;
            else if (node.right == null) return node.left;
            else {
                Node successor = findMin(node.right);
                node.value = successor.value;
                node.right = deleteBST(node.right, successor.value);
            }
        }
        return node;
    }

    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int getBalance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;
        x.right = y;
        y.left = t2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;
        y.left = x;
        x.right = t2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node insertAVL(Node node, int value) {
        if (node == null) return new Node(value);
        if (value < node.value) node.left = insertAVL(node.left, value);
        else if (value > node.value) node.right = insertAVL(node.right, value);
        else return node;

        updateHeight(node);
        int balance = getBalance(node);

        if (balance > 1 && value < node.left.value) return rotateRight(node);
        if (balance < -1 && value > node.right.value) return rotateLeft(node);
        if (balance > 1 && value > node.left.value) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1 && value < node.right.value) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node deleteAVL(Node node, int value) {
        if (node == null) return null;
        if (value < node.value) node.left = deleteAVL(node.left, value);
        else if (value > node.value) node.right = deleteAVL(node.right, value);
        else {
            if (node.left == null || node.right == null) {
                Node temp = (node.left != null) ? node.left : node.right;
                node = temp;
            } else {
                Node successor = findMin(node.right);
                node.value = successor.value;
                node.right = deleteAVL(node.right, successor.value);
            }
        }
        if (node == null) return null;

        updateHeight(node);
        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) return rotateRight(node);
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) return rotateLeft(node);
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node find(Node node, int val) {
        if (node == null) return null;
        if (val == node.value) return node;
        return val < node.value ? find(node.left, val) : find(node.right, val);
    }

    private void resetStates(Node node) {
        if (node == null) return;
        node.state = NodeState.NORMAL;
        resetStates(node.left);
        resetStates(node.right);
    }

    private void positionTree() {
        xCounter = 0;
        assignPositions(root, 1);
        int width = Math.max(700, xCounter * H_GAP + 80);
        int depth = maxDepth(root);
        int height = Math.max(420, depth * V_GAP + 100);
        canvas.setPreferredSize(new Dimension(width, height));
        canvas.revalidate();
    }

    private void assignPositions(Node node, int depth) {
        if (node == null) return;
        assignPositions(node.left, depth + 1);
        node.x = xCounter * H_GAP + 40;
        node.y = depth * V_GAP - 20;
        xCounter++;
        assignPositions(node.right, depth + 1);
    }

    private int maxDepth(Node node) {
        if (node == null) return 0;
        return 1 + Math.max(maxDepth(node.left), maxDepth(node.right));
    }

    private class TreeCanvas extends JPanel {
        private Node drawRoot;

        TreeCanvas() {
            setBackground(new Color(0xFD, 0xFC, 0xF8));
        }

        public void setDrawRoot(Node r) {
            this.drawRoot = r;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (drawRoot == null) {
                g2.setColor(new Color(0x9A, 0x9A, 0x9A));
                g2.setFont(new Font("SansSerif", Font.ITALIC, 16));
                g2.drawString("Tree is empty - insert a value to begin.", 30, 40);
                return;
            }

            drawEdges(g2, drawRoot);
            drawNodes(g2, drawRoot);
        }

        private void drawEdges(Graphics2D g2, Node node) {
            if (node == null) return;
            g2.setColor(new Color(0xB0, 0xB0, 0xB0));
            g2.setStroke(new BasicStroke(2f));

            if (node.left != null) {
                g2.drawLine(node.x, node.y, node.left.x, node.left.y);
            }
            if (node.right != null) {
                g2.drawLine(node.x, node.y, node.right.x, node.right.y);
            }

            drawEdges(g2, node.left);
            drawEdges(g2, node.right);
        }

        private void drawNodes(Graphics2D g2, Node node) {
            if (node == null) return;
            Color fill;

            switch (node.state) {
                case VISITING: fill = COLOR_VISITING; break;
                case PATH: fill = COLOR_PATH; break;
                case FOUND: fill = COLOR_FOUND; break;
                case NOT_FOUND: fill = COLOR_NOT_FOUND; break;
                case NEW: fill = COLOR_NEW; break;
                default: fill = COLOR_NORMAL;
            }

            g2.setColor(fill);
            g2.fillOval(node.x - NODE_RADIUS, node.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
            g2.setColor(COLOR_BORDER);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(node.x - NODE_RADIUS, node.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            String text = String.valueOf(node.value);
            g2.drawString(text, node.x - fm.stringWidth(text) / 2, node.y + fm.getAscent() / 2 - 2);

            drawNodes(g2, node.left);
            drawNodes(g2, node.right);
        }
    }
}

// =====================================================================
// MODULE 2: QUEUES
// =====================================================================
class QueueModulePanel extends JPanel {
    private static final int CAPACITY = 8;
    private static final int BOX_SIZE = 65;
    private static final int BOX_GAP = 14;

    private static final Color COLOR_EMPTY = new Color(0xF2, 0xF3, 0xF4);
    private static final Color COLOR_FILLED = new Color(0xAE, 0xD6, 0xF1);
    private static final Color COLOR_NEW = new Color(0x82, 0xE0, 0xAA);
    private static final Color COLOR_REMOVED = new Color(0xEC, 0x70, 0x63);
    private static final Color COLOR_BORDER = new Color(0x2E, 0x40, 0x53);

    private String mode = "LINEAR";
    private Integer[] arr = new Integer[CAPACITY];
    private int front = -1, rear = -1, count = 0;

    private List<int[]> pq = new ArrayList<>();
    private int pqCounter = 0;

    private javax.swing.Timer animTimer;
    private List<QueueSnapshot> snapshots = new ArrayList<>();
    private int currentStep = 0;

    private JTextField valueField, priorityField;
    private JLabel priorityLabel;
    private JRadioButton linearRadio, circularRadio, dequeRadio, priorityRadio;
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JTextArea logArea, explanationArea;
    private JTextPane codeViewer;
    private DefaultHighlighter highlighter;
    private DefaultHighlighter.DefaultHighlightPainter highlightPainter;
    private JLabel stepLabel, infoLabel;
    private QueueCanvas canvas;

    private String[] currentCodeArray = new String[0];

    private class QueueSnapshot {
        Integer[] arrSnap;
        List<int[]> pqSnap;
        int f, r, c, codeLine, highlightIndex;
        Color highlightColor;
        String logMsg, explanation;

        QueueSnapshot(int line, String log, String exp, int hlIdx, Color hlColor) {
            this.arrSnap = arr.clone();
            this.pqSnap = new ArrayList<>();
            for(int[] entry : pq) {
                this.pqSnap.add(entry.clone());
            }
            this.f = front;
            this.r = rear;
            this.c = count;
            this.codeLine = line;
            this.logMsg = log;
            this.explanation = exp;
            this.highlightIndex = hlIdx;
            this.highlightColor = hlColor;
        }
    }

    private final String[] ENQ_LINEAR_CODE = {
        "void enqueue(int val) {",
        "    if (rear == CAPACITY - 1) return;",
        "    if (front == -1) front = 0;",
        "    rear++;",
        "    arr[rear] = val;",
        "    count++;",
        "}"
    };

    private final String[] DEQ_LINEAR_CODE = {
        "int dequeue() {",
        "    if (front == -1 || front > rear) return;",
        "    int val = arr[front];",
        "    arr[front] = null;",
        "    front++; count--;",
        "    if (front > rear) front = rear = -1;",
        "    return val;",
        "}"
    };

    private final String[] ENQ_CIRC_CODE = {
        "void enqueueCircular(int val) {",
        "    if (count == CAPACITY) return;",
        "    if (front == -1) front = 0;",
        "    rear = (rear + 1) % CAPACITY;",
        "    arr[rear] = val;",
        "    count++;",
        "}"
    };

    private final String[] DEQ_CIRC_CODE = {
        "int dequeueCircular() {",
        "    if (count == 0) return;",
        "    int val = arr[front];",
        "    arr[front] = null;",
        "    if (count == 1) front = rear = -1;",
        "    else front = (front + 1) % CAPACITY;",
        "    count--;",
        "    return val;",
        "}"
    };

    private final String[] DEQ_ADD_FRONT = {
        "void addFront(int val) {",
        "    if (count == CAPACITY) return;",
        "    if (front == -1) { front = 0; rear = 0; }",
        "    else front = (front - 1 + CAPACITY) % CAPACITY;",
        "    arr[front] = val;",
        "    count++;",
        "}"
    };

    private final String[] DEQ_REM_REAR = {
        "int removeRear() {",
        "    if (count == 0) return;",
        "    int val = arr[rear];",
        "    arr[rear] = null;",
        "    if (count == 1) front = rear = -1;",
        "    else rear = (rear - 1 + CAPACITY) % CAPACITY;",
        "    count--;",
        "    return val;",
        "}"
    };

    private final String[] PQ_INSERT = {
        "void insert(int val, int p) {",
        "    if (pq.size() == CAPACITY) return;",
        "    pq.add(new Node(val, p));",
        "    pq.sort((a, b) -> Integer.compare(b.p, a.p));",
        "}"
    };

    private final String[] PQ_REMOVE = {
        "int removeHighestPriority() {",
        "    if (pq.isEmpty()) return null;",
        "    Node n = pq.remove(0); // already sorted",
        "    return n.val;",
        "}"
    };

    public QueueModulePanel() {
        setLayout(new BorderLayout());

        canvas = new QueueCanvas();
        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.setBorder(new TitledBorder("Queue Memory Array"));
        canvasScroll.setMinimumSize(new Dimension(200, 150));

        codeViewer = new JTextPane();
        codeViewer.setEditable(false);
        codeViewer.setFont(new Font("Monospaced", Font.BOLD, 15));
        codeViewer.setBackground(new Color(250, 250, 250));
        codeViewer.setMargin(new Insets(10, 10, 10, 10));

        highlighter = new DefaultHighlighter();
        highlightPainter = new DefaultHighlighter.DefaultHighlightPainter(new Color(0xFF, 0xE0, 0x66));
        codeViewer.setHighlighter(highlighter);

        JScrollPane codeScroll = new JScrollPane(codeViewer);
        codeScroll.setBorder(new TitledBorder("Java Algorithm Viewer"));
        codeScroll.setMinimumSize(new Dimension(150, 100));

        explanationArea = new JTextArea();
        explanationArea.setEditable(false);
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        explanationArea.setMargin(new Insets(10, 10, 10, 10));
        explanationArea.setBackground(new Color(240, 248, 255));

        JScrollPane expScroll = new JScrollPane(explanationArea);
        expScroll.setBorder(new TitledBorder("Step Explanation"));
        expScroll.setMinimumSize(new Dimension(150, 50));

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, codeScroll, expScroll);
        rightSplit.setResizeWeight(0.6);
        rightSplit.setContinuousLayout(true);
        rightSplit.setOneTouchExpandable(true);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, canvasScroll, rightSplit);
        centerSplit.setResizeWeight(0.65);
        centerSplit.setContinuousLayout(true);
        centerSplit.setOneTouchExpandable(true);

        JPanel bottomPanel = buildBottomPanel();
        bottomPanel.setMinimumSize(new Dimension(200, 100));

        JSplitPane mainVerticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, centerSplit, bottomPanel);
        mainVerticalSplit.setResizeWeight(0.70);
        mainVerticalSplit.setContinuousLayout(true);
        mainVerticalSplit.setOneTouchExpandable(true);
        mainVerticalSplit.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        add(buildControlPanel(), BorderLayout.NORTH);
        add(mainVerticalSplit, BorderLayout.CENTER);
    }

    private JPanel buildControlPanel() {
        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setBorder(new EmptyBorder(10, 10, 5, 10));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        linearRadio = new JRadioButton("Linear Queue", true);
        circularRadio = new JRadioButton("Circular Queue");
        dequeRadio = new JRadioButton("Deque");
        priorityRadio = new JRadioButton("Priority Queue");

        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(linearRadio);
        modeGroup.add(circularRadio);
        modeGroup.add(dequeRadio);
        modeGroup.add(priorityRadio);

        row1.add(new JLabel("Mode:"));
        row1.add(linearRadio);
        row1.add(circularRadio);
        row1.add(dequeRadio);
        row1.add(priorityRadio);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        row2.add(new JLabel("Value:"));
        valueField = new JTextField(6);
        row2.add(valueField);

        priorityLabel = new JLabel("Priority:");
        priorityField = new JTextField(4);
        priorityLabel.setVisible(false);
        priorityField.setVisible(false);
        row2.add(priorityLabel);
        row2.add(priorityField);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        JPanel simpleCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton enqueueBtn = new JButton("Enqueue");
        JButton dequeueBtn = new JButton("Dequeue");
        simpleCard.add(enqueueBtn);
        simpleCard.add(Box.createHorizontalStrut(5));
        simpleCard.add(dequeueBtn);

        JPanel dequeCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton addFrontBtn = new JButton("Add Front");
        JButton addRearBtn = new JButton("Add Rear");
        JButton remFrontBtn = new JButton("Remove Front");
        JButton remRearBtn = new JButton("Remove Rear");

        dequeCard.add(addFrontBtn);
        dequeCard.add(Box.createHorizontalStrut(5));
        dequeCard.add(addRearBtn);
        dequeCard.add(Box.createHorizontalStrut(5));
        dequeCard.add(remFrontBtn);
        dequeCard.add(Box.createHorizontalStrut(5));
        dequeCard.add(remRearBtn);

        JPanel priorityCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton insertBtn = new JButton("Insert");
        JButton remHighBtn = new JButton("Remove Highest Priority");

        priorityCard.add(insertBtn);
        priorityCard.add(Box.createHorizontalStrut(5));
        priorityCard.add(remHighBtn);

        cardPanel.add(simpleCard, "SIMPLE");
        cardPanel.add(dequeCard, "DEQUE");
        cardPanel.add(priorityCard, "PRIORITY");

        row2.add(Box.createHorizontalStrut(10));
        row2.add(cardPanel);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton randomBtn = new JButton("Random Fill Queue");
        JButton clearBtn = new JButton("Clear All");

        row3.add(randomBtn);
        row3.add(Box.createHorizontalStrut(10));
        row3.add(clearBtn);

        outer.add(row1);
        outer.add(row2);
        outer.add(row3);

        enqueueBtn.addActionListener(e -> handleEnqueue());
        dequeueBtn.addActionListener(e -> handleDequeue());
        addFrontBtn.addActionListener(e -> handleAddFront());
        addRearBtn.addActionListener(e -> handleEnqueue());
        remFrontBtn.addActionListener(e -> handleDequeue());
        remRearBtn.addActionListener(e -> handleRemoveRear());
        insertBtn.addActionListener(e -> handlePQInsert());
        remHighBtn.addActionListener(e -> handlePQRemove());
        randomBtn.addActionListener(e -> handleRandomFill());
        clearBtn.addActionListener(e -> handleClear());

        ActionListener modeSwitch = e -> {
            if (linearRadio.isSelected()) mode = "LINEAR";
            else if (circularRadio.isSelected()) mode = "CIRCULAR";
            else if (dequeRadio.isSelected()) mode = "DEQUE";
            else mode = "PRIORITY";

            handleClear();
            boolean isPQ = mode.equals("PRIORITY");
            priorityLabel.setVisible(isPQ);
            priorityField.setVisible(isPQ);

            if (isPQ) {
                cardLayout.show(cardPanel, "PRIORITY");
            } else if (mode.equals("DEQUE")) {
                cardLayout.show(cardPanel, "DEQUE");
            } else {
                cardLayout.show(cardPanel, "SIMPLE");
            }
        };

        linearRadio.addActionListener(modeSwitch);
        circularRadio.addActionListener(modeSwitch);
        dequeRadio.addActionListener(modeSwitch);
        priorityRadio.addActionListener(modeSwitch);

        return outer;
    }

    private JPanel buildBottomPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(new EmptyBorder(5, 10, 5, 10));

        JPanel playbackPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnFirst = new JButton("|<< First");
        JButton btnPrev = new JButton("< Prev");
        JButton btnPause = new JButton("|| Pause");
        JButton btnPlay = new JButton("Play >");
        JButton btnNext = new JButton("Next >");
        JButton btnLast = new JButton("Last >>|");

        stepLabel = new JLabel("Step: 0 / 0");
        stepLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        playbackPanel.add(btnFirst);
        playbackPanel.add(btnPrev);
        playbackPanel.add(btnPause);
        playbackPanel.add(btnPlay);
        playbackPanel.add(btnNext);
        playbackPanel.add(btnLast);
        playbackPanel.add(Box.createHorizontalStrut(20));
        playbackPanel.add(stepLabel);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        logArea.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(new TitledBorder("Execution Log"));

        JPanel infoAndLegend = new JPanel(new BorderLayout());
        infoLabel = new JLabel("Front: -   Rear: -   Size: 0 / " + CAPACITY);
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        infoLabel.setBorder(new EmptyBorder(5, 5, 0, 20));

        JLabel legend = new JLabel(
            "<html><b>Legend:</b> " +
            "<font color='#1B6FA8'>&#9632;</font> Filled slot&nbsp;&nbsp;" +
            "<font color='#2E9A5C'>&#9632;</font> Just added&nbsp;&nbsp;" +
            "<font color='#C0392B'>&#9632;</font> Just removed</html>"
        );
        legend.setFont(legend.getFont().deriveFont(Font.PLAIN, 15f));
        legend.setBorder(new EmptyBorder(5, 5, 0, 5));

        infoAndLegend.add(infoLabel, BorderLayout.WEST);
        infoAndLegend.add(legend, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(playbackPanel, BorderLayout.NORTH);
        centerPanel.add(logScroll, BorderLayout.CENTER);

        outer.add(centerPanel, BorderLayout.CENTER);
        outer.add(infoAndLegend, BorderLayout.SOUTH);

        animTimer = new javax.swing.Timer(1000, e -> {
            if (currentStep < snapshots.size() - 1) {
                currentStep++;
                renderStep();
            } else {
                animTimer.stop();
            }
        });

        btnFirst.addActionListener(e -> { animTimer.stop(); currentStep = 0; renderStep(); });
        btnPrev.addActionListener(e -> { animTimer.stop(); if (currentStep > 0) { currentStep--; renderStep(); } });
        btnPause.addActionListener(e -> animTimer.stop());
        btnPlay.addActionListener(e -> { if (currentStep == snapshots.size() - 1) currentStep = 0; animTimer.start(); });
        btnNext.addActionListener(e -> { animTimer.stop(); if (currentStep < snapshots.size() - 1) { currentStep++; renderStep(); } });
        btnLast.addActionListener(e -> { animTimer.stop(); currentStep = Math.max(0, snapshots.size() - 1); renderStep(); });

        appendLog("Queue module ready.");
        return outer;
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("> " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void loadCode(String[] codeLines) {
        currentCodeArray = codeLines;
        StringBuilder sb = new StringBuilder();
        for (String line : codeLines) {
            sb.append(line).append("\n");
        }
        codeViewer.setText(sb.toString());
        highlighter.removeAllHighlights();
    }

    private void renderStep() {
        if (snapshots.isEmpty()) return;

        QueueSnapshot snap = snapshots.get(currentStep);
        canvas.setDrawState(snap);
        canvas.repaint();
        stepLabel.setText("Step: " + (currentStep + 1) + " / " + snapshots.size());
        explanationArea.setText(snap.explanation);

        if (mode.equals("PRIORITY")) {
            infoLabel.setText("Size: " + snap.pqSnap.size() + " / " + CAPACITY);
        } else {
            String fStr = (snap.f == -1) ? "-" : String.valueOf(snap.f);
            String rStr = (snap.r == -1) ? "-" : String.valueOf(snap.r);
            infoLabel.setText("Front: " + fStr + "   Rear: " + rStr + "   Size: " + snap.c + " / " + CAPACITY);
        }

        highlighter.removeAllHighlights();
        if (snap.codeLine < 0 || snap.codeLine >= currentCodeArray.length) return;

        try {
            int startOffset = 0;
            for (int i = 0; i < snap.codeLine; i++) {
                startOffset += currentCodeArray[i].length() + 1;
            }
            highlighter.addHighlight(startOffset, startOffset + currentCodeArray[snap.codeLine].length(), highlightPainter);
        } catch (Exception ex) {
            // Ignore
        }
    }

    private void startPlayback() {
        currentStep = 0;
        renderStep();
        animTimer.start();
    }

    private void takeSnapshot(int line, String log, String exp, int hlIdx, Color hlColor) {
        snapshots.add(new QueueSnapshot(line, log, exp, hlIdx, hlColor));
    }

    private void takeSnapshot(int line, String log, String exp) {
        takeSnapshot(line, log, exp, -1, null);
    }

    private Integer parseValue() {
        String text = valueField.getText().trim();
        if (text.isEmpty()) return null;
        try {
            int v = Integer.parseInt(text);
            valueField.setText("");
            return v;
        } catch (NumberFormatException ex) {
            appendLog("Invalid number.");
            return null;
        }
    }

    private Integer parsePriority() {
        String text = priorityField.getText().trim();
        if (text.isEmpty()) {
            appendLog("Please enter a priority.");
            return null;
        }
        try {
            int p = Integer.parseInt(text);
            priorityField.setText("");
            return p;
        } catch (NumberFormatException ex) {
            appendLog("Invalid priority.");
            return null;
        }
    }

    private void handleEnqueue() {
        Integer val = parseValue();
        if (val == null) return;

        animTimer.stop();
        snapshots.clear();
        appendLog("--- Enqueue " + val + " ---");

        if (mode.equals("LINEAR")) {
            loadCode(ENQ_LINEAR_CODE);
            takeSnapshot(0, "Start Enqueue", "Call enqueue function to insert " + val + ".");
            takeSnapshot(1, "Check overflow", "Check if the rear index has reached the end of the array.");

            if (rear == CAPACITY - 1) {
                takeSnapshot(1, "Queue Overflow!", "The array is full (or rear is blocked). Cannot enqueue.");
                startPlayback();
                return;
            }

            takeSnapshot(2, "Check empty", "If the queue is entirely empty (front == -1), we must initialize the front pointer.");
            if (front == -1) {
                front = 0;
                takeSnapshot(2, "Set front", "Queue was empty. Set front to index 0.");
            }

            rear++;
            takeSnapshot(3, "Increment rear", "Move the rear pointer forward by one spot to prepare for insertion.", rear, null);

            arr[rear] = val;
            takeSnapshot(4, "Insert value", "Place the new value into the array at the rear index.", rear, COLOR_NEW);

            count++;
            takeSnapshot(5, "Increment count", "Increase the total number of items in our queue tracker.", rear, COLOR_NEW);

        } else {
            loadCode(ENQ_CIRC_CODE);
            takeSnapshot(0, "Start Circular Enqueue", "Call enqueue function to insert " + val + " circularly.");
            takeSnapshot(1, "Check overflow", "Check if the total count of items equals the maximum capacity.");

            if (count == CAPACITY) {
                takeSnapshot(1, "Overflow!", "All slots are full. Cannot enqueue.");
                startPlayback();
                return;
            }

            takeSnapshot(2, "Check empty", "If the queue is entirely empty, initialize the front pointer to 0.");
            if (front == -1) {
                front = 0;
                takeSnapshot(2, "Set front", "Queue was empty. Set front to index 0.");
            }

            rear = (rear + 1) % CAPACITY;
            takeSnapshot(3, "Calc circular rear", "Wrap the rear pointer around to the beginning if it reached the end using modulo math.", rear, null);

            arr[rear] = val;
            takeSnapshot(4, "Insert value", "Place the new value into the array at the new rear index.", rear, COLOR_NEW);

            count++;
            takeSnapshot(5, "Increment count", "Increase the total number of items in our queue tracker.", rear, COLOR_NEW);
        }

        startPlayback();
    }

    private void handleDequeue() {
        animTimer.stop();
        snapshots.clear();
        appendLog("--- Dequeue ---");

        if (mode.equals("LINEAR")) {
            loadCode(DEQ_LINEAR_CODE);
            takeSnapshot(0, "Start Dequeue", "Call dequeue function to remove the item at the front.");
            takeSnapshot(1, "Check underflow", "Ensure there is actually something in the queue to remove.");

            if (front == -1 || front > rear) {
                takeSnapshot(1, "Queue Underflow!", "The queue is completely empty. We cannot dequeue.");
                startPlayback();
                return;
            }

            final int f = front;
            takeSnapshot(2, "Read front", "Read and save the value currently sitting at the front index.", f, COLOR_REMOVED);

            arr[front] = null;
            takeSnapshot(3, "Clear memory", "Erase the value from the array memory.", f, COLOR_REMOVED);

            front++;
            count--;
            takeSnapshot(4, "Update pointers", "Increment front and decrement count.", f, null);

            if (front > rear) {
                front = rear = -1;
                takeSnapshot(5, "Reset bounds", "Queue is now empty. Reset both front and rear pointers to -1.");
            } else {
                takeSnapshot(5, "Check bounds", "Queue is not completely empty yet.");
            }

            takeSnapshot(6, "Return", "Return the saved value to the caller.");

        } else {
            loadCode(DEQ_CIRC_CODE);
            takeSnapshot(0, "Start Circular Dequeue", "Call circular dequeue function.");
            takeSnapshot(1, "Check underflow", "Ensure the item count is greater than 0.");

            if (count == 0) {
                takeSnapshot(1, "Underflow!", "The queue is completely empty. We cannot dequeue.");
                startPlayback();
                return;
            }

            final int f = front;
            takeSnapshot(2, "Read front", "Read the value currently at the front index.", f, COLOR_REMOVED);

            arr[front] = null;
            takeSnapshot(3, "Clear memory", "Erase the value from the array memory.", f, COLOR_REMOVED);

            takeSnapshot(4, "Check if last item", "Are we removing the very last item in the queue?");
            if (count == 1) {
                front = rear = -1;
                takeSnapshot(4, "Reset bounds", "Yes. Queue is now completely empty. Reset pointers to -1.");
            } else {
                front = (front + 1) % CAPACITY;
                takeSnapshot(5, "Calc circular front", "No. Move front pointer forward, wrapping around to index 0 if necessary.");
            }

            count--;
            takeSnapshot(6, "Decrement count", "Decrease the total number of items in our queue tracker.");
            takeSnapshot(7, "Return", "Return the saved value.");
        }

        startPlayback();
    }

    private void handleAddFront() {
        Integer val = parseValue();
        if (val == null) return;

        animTimer.stop();
        snapshots.clear();
        appendLog("--- Add Front " + val + " ---");

        loadCode(DEQ_ADD_FRONT);
        takeSnapshot(0, "Start Add Front", "Call function to insert " + val + " directly at the front (Deque specific).");
        takeSnapshot(1, "Check overflow", "Ensure there is room in the array.");

        if (count == CAPACITY) {
            takeSnapshot(1, "Overflow!", "The deque is full.");
            startPlayback();
            return;
        }

        takeSnapshot(2, "Check if empty", "If empty, front and rear both start at 0.");
        if (front == -1) {
            front = 0;
            rear = 0;
            takeSnapshot(2, "Init pointers", "Queue was empty. Set front and rear to 0.");
        } else {
            front = (front - 1 + CAPACITY) % CAPACITY;
            takeSnapshot(3, "Calc new front", "Wrap the front pointer backwards using modulo math.");
        }

        arr[front] = val;
        takeSnapshot(4, "Insert value", "Place the value into the newly calculated front index.", front, COLOR_NEW);

        count++;
        takeSnapshot(5, "Increment count", "Increase the tracked item count.", front, COLOR_NEW);

        startPlayback();
    }

    private void handleRemoveRear() {
        animTimer.stop();
        snapshots.clear();
        appendLog("--- Remove Rear ---");

        loadCode(DEQ_REM_REAR);
        takeSnapshot(0, "Start Remove Rear", "Call function to remove item from the back (Deque specific).");
        takeSnapshot(1, "Check underflow", "Ensure there are items to remove.");

        if (count == 0) {
            takeSnapshot(1, "Underflow!", "The deque is empty.");
            startPlayback();
            return;
        }

        final int r = rear;
        takeSnapshot(2, "Read rear", "Save the value currently at the rear index.", r, COLOR_REMOVED);

        arr[rear] = null;
        takeSnapshot(3, "Clear memory", "Erase the value from the array.", r, COLOR_REMOVED);

        takeSnapshot(4, "Check if last item", "Are we removing the last item in the entire deque?");
        if (count == 1) {
            front = rear = -1;
            takeSnapshot(4, "Reset bounds", "Yes. Reset pointers to -1.");
        } else {
            rear = (rear - 1 + CAPACITY) % CAPACITY;
            takeSnapshot(5, "Calc new rear", "No. Move rear pointer backwards, wrapping around if needed.");
        }

        count--;
        takeSnapshot(6, "Decrement count", "Decrease the tracked item count.");

        startPlayback();
    }

    private void handlePQInsert() {
        Integer val = parseValue();
        Integer p = parsePriority();
        if (val == null || p == null) return;

        animTimer.stop();
        snapshots.clear();
        appendLog("--- Insert Priority " + val + " (P:" + p + ") ---");

        loadCode(PQ_INSERT);
        takeSnapshot(0, "Start PQ Insert", "Call function to insert value based on priority.");
        takeSnapshot(1, "Check capacity", "Ensure the list hasn't hit our artificial capacity limit.");

        if (pq.size() == CAPACITY) {
            takeSnapshot(1, "Queue Full!", "Artificial capacity limit reached.");
            startPlayback();
            return;
        }

        pq.add(new int[]{val, p, pqCounter++});
        takeSnapshot(2, "Add Node", "Create a new Node object and add it to the underlying list. (It is placed at the end temporarily).", pq.size() - 1, COLOR_NEW);

        pq.sort((a, b) -> {
            if (b[1] != a[1]) return b[1] - a[1];
            return a[2] - b[2];
        });

        int newIdx = 0;
        for (int i = 0; i < pq.size(); i++) {
            if (pq.get(i)[2] == pqCounter - 1) {
                newIdx = i;
                break;
            }
        }

        takeSnapshot(3, "Sort List", "Sort the entire list so that the highest priority items move to the front. The new item is highlighted.", newIdx, COLOR_NEW);
        startPlayback();
    }

    private void handlePQRemove() {
        animTimer.stop();
        snapshots.clear();
        appendLog("--- Remove Highest Priority ---");

        loadCode(PQ_REMOVE);
        takeSnapshot(0, "Start PQ Remove", "Call function to pop the highest priority item.");
        takeSnapshot(1, "Check if empty", "Make sure there's an item to remove.");

        if (pq.isEmpty()) {
            takeSnapshot(1, "Queue Empty!", "Nothing to remove.");
            startPlayback();
            return;
        }

        takeSnapshot(2, "Remove from front", "Because we keep the list sorted, the highest priority item is always strictly at index 0. We read and remove it.", 0, COLOR_REMOVED);

        pq.remove(0);
        takeSnapshot(3, "Return value", "The list shifts left automatically. We return the extracted value.");

        startPlayback();
    }

    private void handleRandomFill() {
        animTimer.stop();
        arr = new Integer[CAPACITY];
        front = -1;
        rear = -1;
        count = 0;
        pq.clear();
        pqCounter = 0;

        Random rnd = new Random();
        int items = 5;

        for (int i = 0; i < items; i++) {
            int v = rnd.nextInt(90) + 10;
            if (mode.equals("LINEAR") || mode.equals("CIRCULAR") || mode.equals("DEQUE")) {
                if (front == -1) front = 0;
                rear = (rear + 1) % CAPACITY;
                arr[rear] = v;
                count++;
            } else {
                pq.add(new int[]{v, rnd.nextInt(10) + 1, pqCounter++});
            }
        }

        if (mode.equals("PRIORITY")) {
            pq.sort((a, b) -> {
                if (b[1] != a[1]) return b[1] - a[1];
                return a[2] - b[2];
            });
        }

        snapshots.clear();
        takeSnapshot(0, "Random Fill", "Instantly populated " + items + " random elements into the data structure.");
        startPlayback();
    }

    private void handleClear() {
        animTimer.stop();
        arr = new Integer[CAPACITY];
        front = -1;
        rear = -1;
        count = 0;
        pq.clear();
        pqCounter = 0;
        canvas.setDrawState(null);
        canvas.repaint();
        appendLog("Cleared Queue state.");
    }

    private class QueueCanvas extends JPanel {
        private QueueSnapshot drawState;

        QueueCanvas() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(CAPACITY * (BOX_SIZE + BOX_GAP) + 60, 220));
        }

        public void setDrawState(QueueSnapshot snap) {
            this.drawState = snap;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (drawState == null) return;

            if (mode.equals("PRIORITY")) {
                drawPriority(g2, drawState);
            } else {
                drawArray(g2, drawState);
            }
        }

        private void drawArray(Graphics2D g2, QueueSnapshot snap) {
            int startX = 30;
            int startY = 80;

            for (int i = 0; i < CAPACITY; i++) {
                int x = startX + i * (BOX_SIZE + BOX_GAP);
                int y = startY;

                Color fill = (i == snap.highlightIndex && snap.highlightColor != null)
                    ? snap.highlightColor
                    : (snap.arrSnap[i] != null ? COLOR_FILLED : COLOR_EMPTY);

                g2.setColor(fill);
                g2.fillRect(x, y, BOX_SIZE, BOX_SIZE);
                g2.setColor(COLOR_BORDER);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(x, y, BOX_SIZE, BOX_SIZE);

                if (snap.arrSnap[i] != null) {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                    String text = String.valueOf(snap.arrSnap[i]);
                    g2.drawString(text, x + BOX_SIZE / 2 - g2.getFontMetrics().stringWidth(text) / 2, y + BOX_SIZE / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                }

                g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                g2.setColor(Color.GRAY);
                String idxStr = String.valueOf(i);
                g2.drawString(idxStr, x + BOX_SIZE / 2 - g2.getFontMetrics().stringWidth(idxStr) / 2, y + BOX_SIZE + 22);

                String label = "";
                if (i == snap.f && i == snap.r && snap.c > 0) label = "FRONT/REAR";
                else if (i == snap.f && snap.c > 0) label = "FRONT";
                else if (i == snap.r && snap.c > 0) label = "REAR";

                if (!label.isEmpty()) {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    g2.setColor(new Color(0xB0, 0x3A, 0x2E));
                    g2.drawString(label, x + BOX_SIZE / 2 - g2.getFontMetrics().stringWidth(label) / 2, y - 8);
                }
            }
        }

        private void drawPriority(Graphics2D g2, QueueSnapshot snap) {
            int startX = 30;
            int startY = 80;

            if (snap.pqSnap.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("SansSerif", Font.ITALIC, 16));
                g2.drawString("Priority queue is empty.", startX, startY + 30);
                return;
            }

            for (int i = 0; i < snap.pqSnap.size(); i++) {
                int x = startX + i * (BOX_SIZE + BOX_GAP);
                int y = startY;
                int[] entry = snap.pqSnap.get(i);

                Color fill = (i == snap.highlightIndex && snap.highlightColor != null)
                    ? snap.highlightColor
                    : COLOR_FILLED;

                g2.setColor(fill);
                g2.fillRect(x, y, BOX_SIZE, BOX_SIZE);
                g2.setColor(COLOR_BORDER);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(x, y, BOX_SIZE, BOX_SIZE);

                g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                String text = String.valueOf(entry[0]);
                g2.drawString(text, x + BOX_SIZE / 2 - g2.getFontMetrics().stringWidth(text) / 2, y + BOX_SIZE / 2 - 4);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                String pText = "P:" + entry[1];
                g2.drawString(pText, x + BOX_SIZE / 2 - g2.getFontMetrics().stringWidth(pText) / 2, y + BOX_SIZE / 2 + 18);

                if (i == 0) {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    g2.setColor(new Color(0xB0, 0x3A, 0x2E));
                    g2.drawString("HIGHEST", x + BOX_SIZE / 2 - g2.getFontMetrics().stringWidth("HIGHEST") / 2, y - 8);
                }
            }
        }
    }
}

// =====================================================================
// MODULE 3: GRAPHS
// =====================================================================
class GraphModulePanel extends JPanel {

    private static final int NODE_RADIUS = 22;
    private static final Color COLOR_NORMAL = new Color(0xAE, 0xD6, 0xF1);
    private static final Color COLOR_VISITING = new Color(0xF5, 0xB0, 0x41);
    private static final Color COLOR_VISITED = new Color(0x82, 0xE0, 0xAA);
    private static final Color COLOR_EDGE = new Color(0xB0, 0xB0, 0xB0);
    private static final Color COLOR_EDGE_HL = new Color(0x27, 0x9A, 0x3E);

    private enum NodeVisState { NORMAL, VISITING, VISITED }

    private static class GraphNode {
        String label;
        int x, y;
        NodeVisState state = NodeVisState.NORMAL;

        GraphNode(String label) {
            this.label = label;
        }
    }

    private static class GraphEdge {
        GraphNode u, v;
        int weight;
        boolean highlighted = false;

        GraphEdge(GraphNode u, GraphNode v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }
    }

    private List<GraphNode> nodes = new ArrayList<>();
    private List<GraphEdge> edges = new ArrayList<>();

    private javax.swing.Timer animTimer;
    private List<GraphSnapshot> snapshots = new ArrayList<>();
    private int currentStep = 0;

    private JTextField newNodeField, weightField;
    private JComboBox<String> removeNodeCombo, fromCombo, toCombo, startCombo;
    private JTextArea logArea, explanationArea;
    private JTextPane codeViewer;
    private DefaultHighlighter highlighter;
    private DefaultHighlighter.DefaultHighlightPainter highlightPainter;
    private JLabel stepLabel;
    private GraphCanvas canvas;

    private String[] currentCodeArray = new String[0];

    private class GraphSnapshot {
        Map<GraphNode, NodeVisState> nodeStates = new HashMap<>();
        Map<GraphEdge, Boolean> edgeHighlights = new HashMap<>();
        int codeLine;
        String logMsg, explanation;

        GraphSnapshot(int line, String log, String exp) {
            for (GraphNode n : nodes) {
                nodeStates.put(n, n.state);
            }
            for (GraphEdge e : edges) {
                edgeHighlights.put(e, e.highlighted);
            }
            this.codeLine = line;
            this.logMsg = log;
            this.explanation = exp;
        }
    }

    private final String[] BFS_CODE = {
        "Queue<Node> q = new LinkedList<>();",
        "Set<Node> visited = new HashSet<>();",
        "visited.add(start); q.add(start);",
        "while (!q.isEmpty()) {",
        "    Node u = q.poll();",
        "    for (Edge e : u.edges) {",
        "        Node v = e.getNeighbor(u);",
        "        if (!visited.contains(v)) {",
        "            visited.add(v);",
        "            q.add(v);",
        "        }",
        "    }",
        "}"
    };

    private final String[] DFS_CODE = {
        "Set<Node> visited = new HashSet<>();",
        "void dfs(Node u) {",
        "    visited.add(u);",
        "    for (Edge e : u.edges) {",
        "        Node v = e.getNeighbor(u);",
        "        if (!visited.contains(v)) {",
        "            dfs(v);",
        "        }",
        "    }",
        "}"
    };

    private final String[] DIJKSTRA_CODE = {
        "Map<Node, Integer> dist = new HashMap<>();",
        "dist.put(start, 0); // others infinity",
        "while (unvisited nodes remain) {",
        "    Node u = getUnvisitedNodeWithMinDist();",
        "    visited.add(u);",
        "    for (Edge e : u.edges) {",
        "        Node v = e.getNeighbor(u);",
        "        if (dist.get(u) + e.weight < dist.get(v)) {",
        "            dist.put(v, dist.get(u) + e.weight);",
        "        }",
        "    }",
        "}"
    };

    private final String[] PRIM_CODE = {
        "Map<Node, Integer> key = new HashMap<>();",
        "key.put(start, 0); // others infinity",
        "while (nodes not in MST) {",
        "    Node u = getNodeNotInMSTWithMinKey();",
        "    inMST.add(u);",
        "    for (Edge e : u.edges) {",
        "        Node v = e.getNeighbor(u);",
        "        if (!inMST.contains(v) && e.weight < key.get(v)) {",
        "            key.put(v, e.weight);",
        "            parent.put(v, u);",
        "        }",
        "    }",
        "}"
    };

    public GraphModulePanel() {
        setLayout(new BorderLayout());

        canvas = new GraphCanvas();
        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.setBorder(new TitledBorder("Interactive Graph Canvas (Drag Nodes)"));
        canvasScroll.setMinimumSize(new Dimension(200, 200));

        codeViewer = new JTextPane();
        codeViewer.setEditable(false);
        codeViewer.setFont(new Font("Monospaced", Font.BOLD, 15));
        codeViewer.setBackground(new Color(250, 250, 250));
        codeViewer.setMargin(new Insets(10, 10, 10, 10));

        highlighter = new DefaultHighlighter();
        highlightPainter = new DefaultHighlighter.DefaultHighlightPainter(new Color(0xFF, 0xE0, 0x66));
        codeViewer.setHighlighter(highlighter);

        JScrollPane codeScroll = new JScrollPane(codeViewer);
        codeScroll.setBorder(new TitledBorder("Java Algorithm Viewer"));
        codeScroll.setMinimumSize(new Dimension(150, 100));

        explanationArea = new JTextArea();
        explanationArea.setEditable(false);
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        explanationArea.setMargin(new Insets(10, 10, 10, 10));
        explanationArea.setBackground(new Color(240, 248, 255));

        JScrollPane expScroll = new JScrollPane(explanationArea);
        expScroll.setBorder(new TitledBorder("Step Explanation"));
        expScroll.setMinimumSize(new Dimension(150, 50));

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, codeScroll, expScroll);
        rightSplit.setResizeWeight(0.6);
        rightSplit.setContinuousLayout(true);
        rightSplit.setOneTouchExpandable(true);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, canvasScroll, rightSplit);
        centerSplit.setResizeWeight(0.65);
        centerSplit.setContinuousLayout(true);
        centerSplit.setOneTouchExpandable(true);

        JPanel bottomPanel = buildBottomPanel();
        bottomPanel.setMinimumSize(new Dimension(200, 100));

        JSplitPane mainVerticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, centerSplit, bottomPanel);
        mainVerticalSplit.setResizeWeight(0.75);
        mainVerticalSplit.setContinuousLayout(true);
        mainVerticalSplit.setOneTouchExpandable(true);
        mainVerticalSplit.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        add(buildControlPanel(), BorderLayout.NORTH);
        add(mainVerticalSplit, BorderLayout.CENTER);
        refreshComboBoxes();
    }

    private JPanel buildControlPanel() {
        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setBorder(new EmptyBorder(10, 10, 5, 10));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.add(new JLabel("New Node:"));
        newNodeField = new JTextField(4);
        row1.add(newNodeField);
        JButton addNodeBtn = new JButton("Add Node");
        row1.add(addNodeBtn);
        row1.add(new JSeparator(SwingConstants.VERTICAL));

        row1.add(new JLabel("Remove:"));
        removeNodeCombo = new JComboBox<>();
        row1.add(removeNodeCombo);
        JButton removeNodeBtn = new JButton("Remove Node");
        row1.add(removeNodeBtn);
        row1.add(new JSeparator(SwingConstants.VERTICAL));

        JButton demoGraphBtn = new JButton("Load Demo");
        JButton randGraphBtn = new JButton("Random Graph");
        JButton clearAllBtn = new JButton("Clear All");
        row1.add(demoGraphBtn);
        row1.add(randGraphBtn);
        row1.add(clearAllBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.add(new JLabel("Add Edge - From:"));
        fromCombo = new JComboBox<>();
        row2.add(fromCombo);
        row2.add(new JLabel("To:"));
        toCombo = new JComboBox<>();
        row2.add(toCombo);
        row2.add(new JLabel("Weight:"));
        weightField = new JTextField(4);
        row2.add(weightField);
        JButton addEdgeBtn = new JButton("Add Edge");
        row2.add(addEdgeBtn);
        row2.add(new JSeparator(SwingConstants.VERTICAL));
        JButton circularLayoutBtn = new JButton("Arrange Circular");
        row2.add(circularLayoutBtn);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row3.add(new JLabel("Start Node:"));
        startCombo = new JComboBox<>();
        row3.add(startCombo);
        JButton bfsBtn = new JButton("Run BFS");
        JButton dfsBtn = new JButton("Run DFS");
        JButton dijkstraBtn = new JButton("Run Dijkstra");
        JButton primBtn = new JButton("Run Prim's MST");
        JButton resetColorsBtn = new JButton("Reset Visuals");
        row3.add(bfsBtn);
        row3.add(dfsBtn);
        row3.add(dijkstraBtn);
        row3.add(primBtn);
        row3.add(new JSeparator(SwingConstants.VERTICAL));
        row3.add(resetColorsBtn);

        outer.add(row1);
        outer.add(row2);
        outer.add(row3);

        addNodeBtn.addActionListener(e -> handleAddNode());
        removeNodeBtn.addActionListener(e -> handleRemoveNode());
        demoGraphBtn.addActionListener(e -> handleLoadDemo());
        randGraphBtn.addActionListener(e -> handleRandomGraph());
        clearAllBtn.addActionListener(e -> handleClearAll());
        addEdgeBtn.addActionListener(e -> handleAddEdge());
        circularLayoutBtn.addActionListener(e -> {
            computeCircularPositions();
            canvas.repaint();
        });

        bfsBtn.addActionListener(e -> handleBFS());
        dfsBtn.addActionListener(e -> handleDFS());
        dijkstraBtn.addActionListener(e -> handleDijkstra());
        primBtn.addActionListener(e -> handlePrim());
        resetColorsBtn.addActionListener(e -> {
            resetVisualStates();
            canvas.repaint();
            appendLog("Visual colors reset.");
        });

        return outer;
    }

    private JPanel buildBottomPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(new EmptyBorder(5, 10, 5, 10));

        JPanel playbackPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnFirst = new JButton("|<< First");
        JButton btnPrev = new JButton("< Prev");
        JButton btnPause = new JButton("|| Pause");
        JButton btnPlay = new JButton("Play >");
        JButton btnNext = new JButton("Next >");
        JButton btnLast = new JButton("Last >>|");

        stepLabel = new JLabel("Step: 0 / 0");
        stepLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        playbackPanel.add(btnFirst);
        playbackPanel.add(btnPrev);
        playbackPanel.add(btnPause);
        playbackPanel.add(btnPlay);
        playbackPanel.add(btnNext);
        playbackPanel.add(btnLast);
        playbackPanel.add(Box.createHorizontalStrut(20));
        playbackPanel.add(stepLabel);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        logArea.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(new TitledBorder("Execution Log"));

        JLabel legend = new JLabel(
            "<html><b>Legend:</b> " +
            "<font color='#1B6FA8'>&#9679;</font> Unvisited&nbsp;&nbsp;" +
            "<font color='#C87F00'>&#9679;</font> Visiting&nbsp;&nbsp;" +
            "<font color='#2E9A5C'>&#9679;</font> Visited / MST edge</html>"
        );
        legend.setFont(legend.getFont().deriveFont(Font.PLAIN, 15f));
        legend.setBorder(new EmptyBorder(5, 5, 0, 5));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(playbackPanel, BorderLayout.NORTH);
        centerPanel.add(logScroll, BorderLayout.CENTER);

        outer.add(centerPanel, BorderLayout.CENTER);
        outer.add(legend, BorderLayout.SOUTH);

        // Timer set to 1000ms
        animTimer = new javax.swing.Timer(1000, e -> {
            if (currentStep < snapshots.size() - 1) {
                currentStep++;
                renderStep();
            } else {
                animTimer.stop();
            }
        });

        btnFirst.addActionListener(e -> { animTimer.stop(); currentStep = 0; renderStep(); });
        btnPrev.addActionListener(e -> { animTimer.stop(); if (currentStep > 0) { currentStep--; renderStep(); } });
        btnPause.addActionListener(e -> animTimer.stop());
        btnPlay.addActionListener(e -> { if (currentStep == snapshots.size() - 1) currentStep = 0; animTimer.start(); });
        btnNext.addActionListener(e -> { animTimer.stop(); if (currentStep < snapshots.size() - 1) { currentStep++; renderStep(); } });
        btnLast.addActionListener(e -> { animTimer.stop(); currentStep = Math.max(0, snapshots.size() - 1); renderStep(); });

        appendLog("Graph module ready. Add nodes to start, or click 'Load Demo'. You can Drag & Drop nodes on the canvas!");
        return outer;
    }

    private void refreshComboBoxes() {
        String[] labels = nodes.stream().map(n -> n.label).toArray(String[]::new);
        String prevFrom = (String) fromCombo.getSelectedItem();
        String prevTo = (String) toCombo.getSelectedItem();
        String prevStart = (String) startCombo.getSelectedItem();

        fromCombo.setModel(new DefaultComboBoxModel<>(labels));
        toCombo.setModel(new DefaultComboBoxModel<>(labels));
        startCombo.setModel(new DefaultComboBoxModel<>(labels));
        removeNodeCombo.setModel(new DefaultComboBoxModel<>(labels));

        if (prevFrom != null) fromCombo.setSelectedItem(prevFrom);
        if (prevTo != null) toCombo.setSelectedItem(prevTo);
        if (prevStart != null) startCombo.setSelectedItem(prevStart);
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("> " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void loadCode(String[] codeLines) {
        currentCodeArray = codeLines;
        StringBuilder sb = new StringBuilder();
        for (String line : codeLines) {
            sb.append(line).append("\n");
        }
        codeViewer.setText(sb.toString());
        highlighter.removeAllHighlights();
    }

    private void renderStep() {
        if (snapshots.isEmpty()) return;

        GraphSnapshot snap = snapshots.get(currentStep);
        canvas.setDrawState(snap);
        canvas.repaint();
        stepLabel.setText("Step: " + (currentStep + 1) + " / " + snapshots.size());
        explanationArea.setText(snap.explanation);

        highlighter.removeAllHighlights();
        if (snap.codeLine < 0 || snap.codeLine >= currentCodeArray.length) return;

        try {
            int startOffset = 0;
            for (int i = 0; i < snap.codeLine; i++) {
                startOffset += currentCodeArray[i].length() + 1;
            }
            highlighter.addHighlight(startOffset, startOffset + currentCodeArray[snap.codeLine].length(), highlightPainter);
        } catch (Exception ex) {
            // Ignore
        }
    }

    private void startPlayback() {
        currentStep = 0;
        renderStep();
        animTimer.start();
    }

    private void takeSnapshot(int line, String log, String exp) {
        snapshots.add(new GraphSnapshot(line, log, exp));
    }

    private void handleAddNode() {
        String name = newNodeField.getText().trim();
        if (name.isEmpty()) return;
        if (name.length() > 3) name = name.substring(0, 3);

        final String finalName = name;
        if (nodes.stream().anyMatch(n -> n.label.equalsIgnoreCase(finalName))) {
            appendLog("Node exists.");
            return;
        }

        GraphNode n = new GraphNode(name);
        int cx = Math.max(canvas.getWidth() / 2, 200);
        int cy = Math.max(canvas.getHeight() / 2, 200);
        Random r = new Random();
        n.x = cx + r.nextInt(60) - 30;
        n.y = cy + r.nextInt(60) - 30;

        nodes.add(n);
        newNodeField.setText("");
        refreshComboBoxes();
        canvas.repaint();
        appendLog("Added new node: " + name);
    }

    private void handleRemoveNode() {
        int idx = removeNodeCombo.getSelectedIndex();
        if (idx < 0 || idx >= nodes.size()) return;

        GraphNode toRemove = nodes.get(idx);
        edges.removeIf(e -> e.u == toRemove || e.v == toRemove);
        nodes.remove(idx);

        refreshComboBoxes();
        canvas.repaint();
        appendLog("Removed node: " + toRemove.label);
    }

    private void handleLoadDemo() {
        handleClearAll();
        char[] lbls = {'A', 'B', 'C', 'D', 'E', 'F'};
        for (char c : lbls) {
            nodes.add(new GraphNode(String.valueOf(c)));
        }
        computeCircularPositions();

        edges.add(new GraphEdge(nodes.get(0), nodes.get(1), 4));
        edges.add(new GraphEdge(nodes.get(0), nodes.get(2), 2));
        edges.add(new GraphEdge(nodes.get(1), nodes.get(2), 5));
        edges.add(new GraphEdge(nodes.get(1), nodes.get(3), 10));
        edges.add(new GraphEdge(nodes.get(2), nodes.get(4), 3));
        edges.add(new GraphEdge(nodes.get(4), nodes.get(3), 4));
        edges.add(new GraphEdge(nodes.get(3), nodes.get(5), 11));

        refreshComboBoxes();
        canvas.repaint();
        appendLog("Loaded Demo Graph.");
    }

    private void handleRandomGraph() {
        handleClearAll();
        Random rnd = new Random();
        int n = 6;

        for (int i = 0; i < n; i++) {
            nodes.add(new GraphNode("N" + i));
        }
        computeCircularPositions();

        for (int i = 0; i < n - 1; i++) {
            edges.add(new GraphEdge(nodes.get(i), nodes.get(i + 1), rnd.nextInt(15) + 1));
        }
        for (int i = 0; i < 3; i++) {
            GraphNode u = nodes.get(rnd.nextInt(n));
            GraphNode v = nodes.get(rnd.nextInt(n));
            if (u != v) {
                edges.add(new GraphEdge(u, v, rnd.nextInt(15) + 1));
            }
        }

        refreshComboBoxes();
        canvas.repaint();
        appendLog("Loaded Random Graph.");
    }

    private void handleClearAll() {
        animTimer.stop();
        edges.clear();
        nodes.clear();
        resetVisualStates();
        snapshots.clear();
        canvas.setDrawState(null);
        refreshComboBoxes();
        canvas.repaint();
        appendLog("Cleared canvas entirely.");
    }

    private void computeCircularPositions() {
        int n = nodes.size();
        if (n == 0) return;

        int cx = Math.max(canvas.getWidth() / 2, 250);
        int cy = Math.max(canvas.getHeight() / 2, 200);
        int r = Math.min(200, 50 + (n * 25));

        for (int i = 0; i < n; i++) {
            double angle = (2 * Math.PI * i / n) - (Math.PI / 2);
            nodes.get(i).x = cx + (int) (r * Math.cos(angle));
            nodes.get(i).y = cy + (int) (r * Math.sin(angle));
        }
    }

    private void handleAddEdge() {
        int fromIdx = fromCombo.getSelectedIndex();
        int toIdx = toCombo.getSelectedIndex();

        if (fromIdx < 0 || toIdx < 0 || fromIdx == toIdx) return;

        String wText = weightField.getText().trim();
        int w;
        try {
            w = Integer.parseInt(wText);
        } catch (NumberFormatException ex) {
            return;
        }

        GraphNode u = nodes.get(fromIdx);
        GraphNode v = nodes.get(toIdx);

        edges.removeIf(e -> (e.u == u && e.v == v) || (e.u == v && e.v == u));
        edges.add(new GraphEdge(u, v, w));

        weightField.setText("");
        canvas.repaint();
        appendLog("Added edge between " + u.label + " and " + v.label);
    }

    // --- Graph Algorithms ---
    private void handleBFS() {
        int startIdx = startCombo.getSelectedIndex();
        if (startIdx < 0) return;

        animTimer.stop();
        snapshots.clear();
        resetVisualStates();
        loadCode(BFS_CODE);
        appendLog("--- Starting BFS from " + nodes.get(startIdx).label + " ---");

        List<GraphNode> q = new LinkedList<>();
        Set<GraphNode> visited = new HashSet<>();
        GraphNode start = nodes.get(startIdx);

        takeSnapshot(0, "Init Queue", "Initialize an empty Queue to keep track of the frontier (nodes we need to explore).");
        takeSnapshot(1, "Init visited set", "Initialize a Set to track which nodes we have already seen, preventing infinite loops.");

        visited.add(start);
        q.add(start);
        start.state = NodeVisState.VISITED;
        takeSnapshot(2, "Add start node", "Mark the starting node (" + start.label + ") as visited and add it to the back of our queue.");

        while (!q.isEmpty()) {
            takeSnapshot(3, "Check queue condition", "The queue is not empty, so there are still nodes left to explore.");

            GraphNode u = q.remove(0);
            u.state = NodeVisState.VISITING;
            takeSnapshot(4, "Dequeue node", "We remove the front node (" + u.label + ") from the queue to process it. It turns orange to show it is currently active.");

            for (GraphEdge e : edges) {
                if (e.u != u && e.v != u) continue;

                GraphNode v = (e.u == u) ? e.v : e.u;
                e.highlighted = true;

                takeSnapshot(5, "Iterate edges", "Look at the edges connected to our active node " + u.label + ".");
                takeSnapshot(6, "Find neighbor", "Found connected neighbor: " + v.label + ".");
                takeSnapshot(7, "Check if visited", "Has neighbor " + v.label + " been visited yet?");

                if (!visited.contains(v)) {
                    visited.add(v);
                    v.state = NodeVisState.VISITED;
                    takeSnapshot(8, "Mark visited", "No, it is newly discovered! Mark " + v.label + " as visited (green).");

                    q.add(v);
                    takeSnapshot(9, "Enqueue neighbor", "Add " + v.label + " to the queue so we can explore its neighbors later.");
                } else {
                    takeSnapshot(7, "Already visited", "Yes, " + v.label + " is already in our visited set. We skip it.");
                }
                e.highlighted = false;
            }
            u.state = NodeVisState.VISITED;
            takeSnapshot(12, "Finish exploring", "We have checked all neighbors of " + u.label + ". We are done with this node.");
        }
        takeSnapshot(3, "Algorithm complete", "The queue is empty. We have explored all reachable nodes from the start point. BFS is complete!");
        startPlayback();
    }

    private void handleDFS() {
        int startIdx = startCombo.getSelectedIndex();
        if (startIdx < 0) return;

        animTimer.stop();
        snapshots.clear();
        resetVisualStates();
        loadCode(DFS_CODE);
        appendLog("--- Starting DFS from " + nodes.get(startIdx).label + " ---");

        Set<GraphNode> visited = new HashSet<>();
        takeSnapshot(0, "Init visited set", "Initialize a Set to track which nodes we have already seen.");

        dfsHelper(nodes.get(startIdx), visited);

        takeSnapshot(9, "DFS Complete", "The initial recursive call has returned. We have explored all reachable paths. DFS is complete!");
        startPlayback();
    }

    private void dfsHelper(GraphNode u, Set<GraphNode> visited) {
        u.state = NodeVisState.VISITING;
        takeSnapshot(1, "dfs(" + u.label + ") called", "We enter the recursive DFS function for node " + u.label + ". It becomes the active node (orange).");

        visited.add(u);
        u.state = NodeVisState.VISITED;
        takeSnapshot(2, "Mark visited", "We immediately mark " + u.label + " as visited (green) so we don't process it again.");

        for (GraphEdge e : edges) {
            if (e.u != u && e.v != u) continue;

            GraphNode v = (e.u == u) ? e.v : e.u;
            e.highlighted = true;

            takeSnapshot(3, "Iterate edges", "Looking for paths leading out of " + u.label + ".");
            takeSnapshot(4, "Find neighbor", "Found connected neighbor: " + v.label + ".");
            takeSnapshot(5, "Check if visited", "Has neighbor " + v.label + " been visited yet?");

            if (!visited.contains(v)) {
                takeSnapshot(6, "Recurse deeper", v.label + " is unvisited! We pause what we are doing here and dive deeper by recursively calling DFS on " + v.label + ".");
                e.highlighted = false;

                dfsHelper(v, visited);

                u.state = NodeVisState.VISITING;
                takeSnapshot(6, "Backtrack", "The recursive call for " + v.label + " finished. We backtrack to " + u.label + " and resume checking its remaining edges.");
            } else {
                takeSnapshot(5, "Already visited", "Yes, " + v.label + " has already been visited. We skip this path.");
                e.highlighted = false;
            }
        }

        u.state = NodeVisState.VISITED;
        takeSnapshot(8, "Finish processing", "No more unvisited neighbors for " + u.label + ". We return from this function call.");
    }

    private void handleDijkstra() {
        int startIdx = startCombo.getSelectedIndex();
        if (startIdx < 0) return;

        animTimer.stop();
        snapshots.clear();
        resetVisualStates();
        loadCode(DIJKSTRA_CODE);
        appendLog("--- Starting Dijkstra's from " + nodes.get(startIdx).label + " ---");

        Map<GraphNode, Integer> dist = new HashMap<>();
        Set<GraphNode> visited = new HashSet<>();

        for (GraphNode n : nodes) {
            dist.put(n, Integer.MAX_VALUE);
        }

        GraphNode start = nodes.get(startIdx);
        dist.put(start, 0);

        takeSnapshot(0, "Init dist map", "Create a map/array to store the shortest known distance to every node. Initially, all are infinity.");
        takeSnapshot(1, "Set start distance", "The distance from the start node to itself is obviously 0.");

        while (visited.size() < nodes.size()) {
            takeSnapshot(2, "Check remaining nodes", "There are still unvisited nodes left in the graph.");

            GraphNode u = null;
            int minDist = Integer.MAX_VALUE;
            for (GraphNode n : nodes) {
                if (!visited.contains(n) && dist.get(n) < minDist) {
                    minDist = dist.get(n);
                    u = n;
                }
            }

            if (u == null) break;

            u.state = NodeVisState.VISITING;
            takeSnapshot(3, "Pick min dist node", "Scan all unvisited nodes to find the one with the smallest distance. We pick " + u.label + " (Distance: " + minDist + ").");

            visited.add(u);
            u.state = NodeVisState.VISITED;
            takeSnapshot(4, "Mark visited", "We are certain this is the absolute shortest path to " + u.label + ". Mark it visited.");

            for (GraphEdge e : edges) {
                if (e.u != u && e.v != u) continue;

                GraphNode v = (e.u == u) ? e.v : e.u;

                if (!visited.contains(v)) {
                    e.highlighted = true;
                    takeSnapshot(5, "Check neighbor edges", "Look at the edges leading to unvisited neighbors.");
                    takeSnapshot(6, "Analyze neighbor", "Found neighbor " + v.label + " via an edge weighing " + e.weight + ".");

                    String vDistStr = (dist.get(v) == Integer.MAX_VALUE) ? "∞" : String.valueOf(dist.get(v));
                    takeSnapshot(7, "Compare distances", "Is our path through " + u.label + " (" + dist.get(u) + " + " + e.weight + ") shorter than the previous best path to " + v.label + " (" + vDistStr + ")?");

                    if (dist.get(u) + e.weight < dist.get(v)) {
                        dist.put(v, dist.get(u) + e.weight);
                        takeSnapshot(8, "Update distance", "Yes! We found a faster route. Update the shortest distance to " + v.label + " to " + dist.get(v) + ".");
                    } else {
                        takeSnapshot(7, "Path not shorter", "No, the existing path is better or equal. Ignore this route.");
                    }
                    e.highlighted = false;
                }
            }
        }

        StringBuilder res = new StringBuilder("Final Distances: ");
        for (GraphNode n : nodes) {
            res.append(n.label).append("=").append(dist.get(n) == Integer.MAX_VALUE ? "∞" : dist.get(n)).append("  ");
        }
        takeSnapshot(11, "Algorithm complete", "Dijkstra's Algorithm has finished calculating the shortest paths. " + res.toString());

        startPlayback();
    }

    private void handlePrim() {
        int startIdx = startCombo.getSelectedIndex();
        if (startIdx < 0) return;

        animTimer.stop();
        snapshots.clear();
        resetVisualStates();
        loadCode(PRIM_CODE);
        appendLog("--- Starting Prim's MST from " + nodes.get(startIdx).label + " ---");

        Map<GraphNode, Integer> key = new HashMap<>();
        Map<GraphNode, GraphEdge> parentEdge = new HashMap<>();
        Set<GraphNode> inMST = new HashSet<>();

        for (GraphNode n : nodes) {
            key.put(n, Integer.MAX_VALUE);
        }

        GraphNode start = nodes.get(startIdx);
        key.put(start, 0);

        takeSnapshot(0, "Init key map", "Create a map/array to store the cheapest edge weight connecting a node to the MST. Initially infinity.");
        takeSnapshot(1, "Set start key", "Set the start node's key to 0 so it is picked first.");

        while (inMST.size() < nodes.size()) {
            takeSnapshot(2, "Check MST nodes", "There are still nodes that haven't been added to the Minimum Spanning Tree.");

            GraphNode u = null;
            int minKey = Integer.MAX_VALUE;

            for (GraphNode n : nodes) {
                if (!inMST.contains(n) && key.get(n) < minKey) {
                    minKey = key.get(n);
                    u = n;
                }
            }
            if (u == null) break;

            u.state = NodeVisState.VISITING;
            takeSnapshot(3, "Pick min key node", "Find the node outside the MST with the smallest connecting edge. Pick " + u.label + " (Key: " + minKey + ").");

            inMST.add(u);
            u.state = NodeVisState.VISITED;

            GraphEdge pEdge = parentEdge.get(u);
            if (pEdge != null) pEdge.highlighted = true;

            takeSnapshot(4, "Add to MST", "Permanently add " + u.label + " to the MST. Highlight the edge that connected it.");

            for (GraphEdge e : edges) {
                if (e.u != u && e.v != u) continue;

                GraphNode v = (e.u == u) ? e.v : e.u;
                if (!inMST.contains(v)) {
                    takeSnapshot(5, "Check neighbors", "Look at edges connecting to nodes still outside the MST.");
                    takeSnapshot(6, "Analyze neighbor", "Edge to neighbor " + v.label + " weighs " + e.weight + ".");

                    String vKeyStr = (key.get(v) == Integer.MAX_VALUE) ? "∞" : String.valueOf(key.get(v));
                    takeSnapshot(7, "Compare weights", "Is this new edge (" + e.weight + ") cheaper than the current best known connection to " + v.label + " (" + vKeyStr + ")?");

                    if (e.weight < key.get(v)) {
                        key.put(v, e.weight);
                        parentEdge.put(v, e);
                        takeSnapshot(8, "Update key & parent", "Yes! It's a cheaper connection. Update " + v.label + "'s key to " + e.weight + " and remember this edge.");
                    } else {
                        takeSnapshot(7, "Not cheaper", "No, we already know a cheaper or equal way to connect " + v.label + ". Ignore.");
                    }
                }
            }
        }
        takeSnapshot(12, "Algorithm complete", "Prim's Algorithm has finished building the Minimum Spanning Tree!");
        startPlayback();
    }

    private void resetVisualStates() {
        for (GraphNode n : nodes) {
            n.state = NodeVisState.NORMAL;
        }
        for (GraphEdge e : edges) {
            e.highlighted = false;
        }
        highlighter.removeAllHighlights();
    }

    private class GraphCanvas extends JPanel {
        private GraphNode draggedNode = null;
        private GraphSnapshot drawState = null;

        GraphCanvas() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(600, 500));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    for (int i = nodes.size() - 1; i >= 0; i--) {
                        GraphNode n = nodes.get(i);
                        if (Math.hypot(n.x - e.getX(), n.y - e.getY()) <= NODE_RADIUS) {
                            draggedNode = n;
                            break;
                        }
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    draggedNode = null;
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (draggedNode != null) {
                        draggedNode.x = Math.max(NODE_RADIUS, Math.min(getWidth() - NODE_RADIUS, e.getX()));
                        draggedNode.y = Math.max(NODE_RADIUS, Math.min(getHeight() - NODE_RADIUS, e.getY()));
                        repaint();
                    }
                }
            });
        }

        public void setDrawState(GraphSnapshot snap) {
            this.drawState = snap;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (nodes.isEmpty()) {
                g2.setColor(Color.LIGHT_GRAY);
                g2.setFont(new Font("SansSerif", Font.ITALIC, 16));
                g2.drawString("Canvas is empty. Add a node from the control panel.", 40, 50);
            }

            for (GraphEdge e : edges) {
                boolean isHl = drawState != null ? drawState.edgeHighlights.getOrDefault(e, false) : e.highlighted;

                g2.setColor(isHl ? COLOR_EDGE_HL : COLOR_EDGE);
                g2.setStroke(new BasicStroke(isHl ? 4f : 2f));
                g2.drawLine(e.u.x, e.u.y, e.v.x, e.v.y);

                int mx = (e.u.x + e.v.x) / 2;
                int my = (e.u.y + e.v.y) / 2;

                g2.setColor(Color.WHITE);
                g2.fillRect(mx - 10, my - 9, 20, 16);
                g2.setColor(new Color(0x2E, 0x40, 0x53));
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));

                String wt = String.valueOf(e.weight);
                g2.drawString(wt, mx - g2.getFontMetrics().stringWidth(wt) / 2, my + 4);
            }

            for (GraphNode n : nodes) {
                NodeVisState state = drawState != null ? drawState.nodeStates.getOrDefault(n, NodeVisState.NORMAL) : n.state;
                Color fill = (state == NodeVisState.VISITING) ? COLOR_VISITING : (state == NodeVisState.VISITED) ? COLOR_VISITED : COLOR_NORMAL;

                g2.setColor(fill);
                g2.fillOval(n.x - NODE_RADIUS, n.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
                g2.setColor(new Color(0x2E, 0x40, 0x53));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(n.x - NODE_RADIUS, n.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

                g2.setFont(new Font("SansSerif", Font.BOLD, 15));
                g2.drawString(n.label, n.x - g2.getFontMetrics().stringWidth(n.label) / 2, n.y + g2.getFontMetrics().getAscent() / 2 - 2);
            }
        }
    }
}