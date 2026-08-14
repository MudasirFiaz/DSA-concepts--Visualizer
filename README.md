# 🌳 DSA Visualizer
*A Java Swing-based Data Structure & Algorithm Visualization Tool*

![Java](https://img.shields.io/badge/Language-Java-orange)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![Graphics2D](https://img.shields.io/badge/Graphics-Graphics2D-green)
![Status](https://img.shields.io/badge/Project-Completed-brightgreen)

---

# 📖 Overview

DSA Visualizer is a desktop application developed using **Java Swing** to help students understand Data Structures and Algorithms through interactive visualization.

Instead of simply displaying the final result, the application animates every step of an algorithm while simultaneously showing:

- Tree/Queue/Graph visualization
- Execution logs
- Code highlighting
- Step-by-step explanation
- Playback controls

The project was designed for educational purposes so beginners can understand exactly how every algorithm works internally.

---

# ✨ Features

## 🌳 Tree Visualizer

Supports

- Binary Search Tree (BST)
- AVL Tree

Operations

- Insert
- Delete
- Search
- Inorder Traversal
- Preorder Traversal
- Postorder Traversal
- Level Order Traversal
- Tree Reset

Visualization Features

- Animated insertion
- Animated deletion
- Animated searching
- Step-by-step playback
- Current node highlighting
- Edge visualization
- Automatic node positioning

---

## 📋 Queue Visualizer

Supports

- Enqueue
- Dequeue
- Peek
- Clear Queue

Visualization Features

- Dynamic queue animation
- Front & Rear pointer visualization
- Step-by-step execution
- Execution logs
- Playback controls

---

## 📈 Graph Visualizer

Supports graph visualization and graph algorithm animations.

Features

- Vertex creation
- Edge creation
- Graph visualization
- Animated graph traversal
- Execution log
- Step explanation
- Playback support

---

# 🛠 Technologies Used

| Technology | Purpose |
|------------|----------|
| Java | Programming Language |
| Java Swing | GUI Development |
| Graphics2D | Drawing Trees, Graphs and Queue |
| Java Collections | Data Storage |
| Timer | Animation |
| Event Listeners | User Interaction |
| Object Oriented Programming | Project Structure |

---

# 🏗 Software Architecture

```
                    TreeVisualizer (JFrame)
                             │
               ┌─────────────┴──────────────┐
               │                            │
         TreePanel (JPanel)          GUI Components
               │
 ┌─────────────┼─────────────────────────────────────┐
 │             │             │                       │
Node      TreeCanvas    TreeSnapshot          Playback System
 │             │             │                       │
BST/AVL     Graphics2D    ArrayList         Timer Animation
```

---

# 🎨 GUI Components Used

The application is built entirely using Java Swing.

GUI Components

- JFrame
- JPanel
- JButton
- JTextField
- JTextPane
- JTextArea
- JScrollPane
- JComboBox
- JLabel
- JSplitPane
- BorderLayout
- FlowLayout
- GridLayout
- BorderFactory
- TitledBorder

---

# 🌳 Tree Module

The Tree Module is the core component of the application.

It allows users to visualize every operation performed on Binary Search Trees and AVL Trees.

---

## Supported Trees

### Binary Search Tree

Supports

- Insert
- Delete
- Search
- Traversals

---

### AVL Tree

Supports

- Insert
- Delete
- Search
- Automatic Balancing

AVL Rotations

- Left Rotation
- Right Rotation
- Left Right Rotation
- Right Left Rotation

---

# Tree Operations

## Insert

When a value is inserted

- Compare with root
- Move left or right
- Find correct position
- Create node
- Update visualization
- Generate snapshots

---

## Delete

Deletion supports

- Leaf Node
- One Child
- Two Children

Every step is visualized.

---

## Search

Search operation

- Starts from root
- Compares values
- Moves left/right
- Highlights visited nodes
- Stops when node is found

---

## Traversals

Supports

- Inorder
- Preorder
- Postorder
- Level Order

Traversal path is animated step-by-step.

---

# 🎨 Tree Drawing

The tree is drawn using Graphics2D.

Each node stores

```
value
left child
right child
x position
y position
```

The drawing process

1. Calculate node positions
2. Draw edges
3. Draw circles
4. Draw node values
5. Highlight current node

Methods used

- paintComponent()
- drawNode()
- drawEdges()
- drawString()
- drawLine()
- fillOval()

---

# 📸 Snapshot System

Instead of drawing directly during execution, every important step is stored as a Snapshot.

Each Snapshot contains

- Deep copy of tree
- Current highlighted node
- Current line number
- Execution log
- Explanation

Snapshots are stored inside

```java
ArrayList<TreeSnapshot>
```

Each snapshot represents one frame of animation.

---

# ▶ Playback System

Playback allows users to observe every algorithm step.

Controls

- Play
- Pause
- Next
- Previous
- Reset

Animation is controlled using

```java
javax.swing.Timer
```

Every timer tick

```
Next Snapshot

↓

Render Snapshot

↓

Update GUI

↓

Repaint Tree
```

---

# 🖍 Code Highlighting

The application highlights the currently executing line of the algorithm.

Every snapshot stores

- Current line number

During playback

- Previous highlight removed
- Current line highlighted

This helps students understand which instruction is executing.

---

# 📜 Execution Log

Every operation produces logs.

Example

```
Insert 50

Visited 30

Move Left

Inserted Node

Rotation Performed

Search Complete
```

---

# 💡 Explanation Panel

Each animation step also contains an explanation.

Example

```
Comparing 40 with 50

40 is smaller than 50

Moving Left
```

This makes the visualization educational.

---

# 📈 Queue Module

The Queue Visualizer demonstrates queue operations visually.

Supported Operations

- Enqueue
- Dequeue
- Peek
- Clear

Visualization includes

- Front pointer
- Rear pointer
- Dynamic queue boxes
- Step-by-step animation
- Execution logs
- Playback

---

# 📊 Graph Module

Graph module provides graph visualization.

Features

- Vertex visualization
- Edge visualization
- Graph animations
- Execution logs
- Explanation panel
- Playback controls

---

# 🧠 Object Oriented Programming Concepts Used

The project follows Object Oriented Programming principles.

Used Concepts

- Classes
- Objects
- Inheritance
- Encapsulation
- Polymorphism
- Abstraction
- Inner Classes

Examples

```
TreeCanvas extends JPanel

TreeVisualizer extends JFrame
```

---

# 📚 Data Structures Used

- Binary Search Tree
- AVL Tree
- Queue
- Graph
- ArrayList
- Lists

---

# ⚙ Algorithms Used

Tree

- BST Insert
- BST Delete
- BST Search
- Tree Traversals
- AVL Rotations

Queue

- Enqueue
- Dequeue
- Peek

Graph

- Graph Traversal
- Graph Visualization Algorithms

---

# 🎨 Graphics Used

Graphics are created using

```
Graphics2D
```

Functions

- drawLine()
- drawOval()
- fillOval()
- drawString()
- setColor()
- setStroke()

---

# ⚡ Event Driven Programming

The application uses Java Swing's event-driven programming model.

User interactions

- Button Click
- Mouse Events
- Combo Box Selection
- Playback Buttons

Handled using

```
ActionListener
```

---

# 🖥 Project Workflow

```
User

↓

Enter Value

↓

Press Button

↓

ActionListener

↓

Algorithm Executes

↓

Generate Snapshots

↓

Store in ArrayList

↓

Timer Starts

↓

Render Snapshot

↓

Update Code

↓

Update Explanation

↓

Update Execution Log

↓

Draw Tree using Graphics2D

↓

Display Animation
```

---

# 🚀 How to Run

1. Open the project in IntelliJ IDEA or Eclipse.
2. Ensure Java JDK is installed.
3. Compile the project.
4. Run

```
TreeVisualizer.java
```

5. The application window will open.

---

# 📁 Project Structure

```
src/

│

├── TreeVisualizer.java

├── TreePanel

├── TreeCanvas

├── Node

├── TreeSnapshot

├── Queue Module

├── Graph Module

└── Resources
```

---

# 🎯 Educational Purpose

The objective of this project is to simplify the learning of Data Structures and Algorithms through graphical visualization.

Students can

- Understand every algorithm step
- Observe tree balancing
- Follow traversal order
- Replay operations
- Learn algorithm execution visually

---

# 🔮 Future Improvements

Possible future enhancements

- Heap Visualization
- Linked List Visualization
- Stack Visualization
- Sorting Algorithm Animation
- Searching Algorithm Animation
- Dark Theme
- Save Animation
- Export Tree as Image
- Zoom Support
- Speed Control
- Undo/Redo
- Random Tree Generator

---

# 👨‍💻 Author

**Mudasir Khan**

Bachelor of Computer Science (BCS)

COMSATS University Islamabad

---

# 📄 License

This project was developed for educational purposes as part of a university Data Structures & Algorithms course.

Feel free to use and modify it for learning purposes.
