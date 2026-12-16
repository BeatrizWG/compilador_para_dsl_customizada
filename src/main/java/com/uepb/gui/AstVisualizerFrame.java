package com.uepb.gui;

import com.uepb.ast.AstNode;
import com.uepb.ast.AstTreeBuilderVisitor;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;

public class AstVisualizerFrame {

    public static void show(AstNode astRoot) {
        SwingUtilities.invokeLater(() -> {
            DefaultMutableTreeNode rootTreeNode = new AstTreeBuilderVisitor().build(astRoot);
            JTree tree = new JTree(rootTreeNode);
            tree.setFont(new Font("Consolas", Font.PLAIN, 14));

            for (int i = 0; i < tree.getRowCount(); i++) {
                tree.expandRow(i);
            }

            JFrame frame = new JFrame("Abstract Syntax Tree (AST)");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.add(new JScrollPane(tree), BorderLayout.CENTER);
            frame.setSize(new Dimension(600, 500));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}