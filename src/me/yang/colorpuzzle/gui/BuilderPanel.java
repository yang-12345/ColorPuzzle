package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;
import me.yang.colorpuzzle.util.math.Vec2f;
import me.yang.colorpuzzle.util.math.ClassicGraph;
import me.yang.colorpuzzle.util.math.UndirectedEdge;

import java.awt.*;

public class BuilderPanel extends FancyPanel {
    private final ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>> graph;
    private Status status = Status.MOVING;

    public BuilderPanel(MainPanel parent) {
        super(parent);
        this.graph = new ClassicGraph<>();
        this.setLayout(null);
        this.setBackground(Color.WHITE);

        FancyButton addVertexButton = new FancyButton("添加顶点");
        addVertexButton.setBounds(5, 5, 80, 28);
        addVertexButton.addActionListener(e -> {
            VertexComponent v = new VertexComponent(String.valueOf(1 + this.graph.size()), Vec2f.ZERO);
            PuzzleUtil.setPosition(v, 50, 15);
            this.graph.addVertex(v);
        });
        //this.add(addVertexButton);

        FancyButton moveVertexButton = new FancyButton("移动模式");
        moveVertexButton.setBounds(90, 5, 80, 28);
        moveVertexButton.addActionListener(e -> this.status = Status.MOVING);
        //this.add(moveVertexButton);

        FancyButton connectEdgeButton = new FancyButton("连接模式");
        connectEdgeButton.setBounds(175, 5, 80, 28);
        connectEdgeButton.addActionListener(e -> this.status = Status.CONNECTING);
        //this.add(connectEdgeButton);

        FancyButton deleteButton = new FancyButton("删除模式");
        deleteButton.setBounds(260, 5, 80, 28);
        deleteButton.addActionListener(e -> this.status = Status.CONNECTING);
        //this.add(deleteButton);

        FancyButton clearButton = new FancyButton("清除所有");
        clearButton.setBounds(345, 5, 80, 28);
        clearButton.addActionListener(e -> {
            this.graph.clear();
        });
        //this.add(clearButton);

        FancyLabel label = new FancyLabel("Builder模式");
        label.setFont(label.getFont().deriveFont(30.0F));
        label.setBounds(30, 10, 500, 40);
        this.add(label);

        FancyLabel label2 = new FancyLabel("摸了 没做完");
        label2.setForeground(Color.LIGHT_GRAY);
        label2.setFont(label2.getFont().deriveFont(Font.PLAIN));
        label2.setBounds(32, 50, 500, 26);
        this.add(label2);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }

    enum Status {
        MOVING,
        CONNECTING,
        DELETING
    }
}
