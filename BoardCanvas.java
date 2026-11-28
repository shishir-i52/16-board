package com.sixteenboard.ui;

import com.sixteenboard.logic.BoardGraph;
import com.sixteenboard.model.Board;
import com.sixteenboard.model.Piece;
import com.sixteenboard.model.Player;
import com.sixteenboard.model.Position;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.Set;
import java.util.function.IntConsumer;


public final class BoardCanvas extends Region {
    private static final double MIN_Y = -BoardGraph.TRIANGLE_HEIGHT;
    private static final double MAX_Y = 4 + BoardGraph.TRIANGLE_HEIGHT;
    private static final double PAD = 0.7; 

    private static final double PIECE_RADIUS = 0.22; 

    private final Canvas canvas = new Canvas();
    private final BoardGraph graph;
    private final Board board;
    private final Image wood;

    private int selected = -1;
    private Set<Integer> destinations = Set.of();
    private IntConsumer onPositionClicked = id -> { };

    private double unit;
    private double originX;
    private double originY;

    public BoardCanvas(BoardGraph graph, Board board) {
        this.graph = graph;
        this.board = board;
        this.wood = new Image(getClass().getResourceAsStream("/images/wood-texture.png"));
        getChildren().add(canvas);
        canvas.setOnMouseClicked(e -> {
            int id = positionAt(e.getX(), e.getY());
            if (id >= 0) onPositionClicked.accept(id);
        });
    }

    public void setOnPositionClicked(IntConsumer handler) { this.onPositionClicked = handler; }

    public void setSelection(int selectedId, Set<Integer> legalDestinations) {
        this.selected = selectedId;
        this.destinations = legalDestinations;
    }

    @Override
    protected void layoutChildren() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        redraw();
    }

    @Override protected double computePrefWidth(double height) { return 560; }

    @Override protected double computePrefHeight(double width) { return 900; }

    

    private double px(double x) { return originX + x * unit; }

    private double py(double y) { return originY + y * unit; }

    
    private int positionAt(double mx, double my) {
        int best = -1;
        double bestDist = unit * 0.3;
        for (int id = 0; id < graph.size(); id++) {
            Position p = graph.position(id);
            double d = Math.hypot(mx - px(p.x()), my - py(p.y()));
            if (d <= bestDist) {
                bestDist = d;
                best = id;
            }
        }
        return best;
    }

    

    public void redraw() {
        double w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        double totalW = 4 + 2 * PAD;
        double totalH = (MAX_Y - MIN_Y) + 2 * PAD;
        unit = Math.min(w * 0.97 / totalW, h * 0.97 / totalH);
        originX = w / 2 - 2 * unit;
        originY = h / 2 - 2 * unit; 

        drawPlate(g);
        drawLines(g);
        drawIntersections(g);
        drawDestinations(g);
        drawPieces(g);
        drawSelection(g);
    }

    private void drawPlate(GraphicsContext g) {
        double left = px(-PAD), top = py(MIN_Y - PAD);
        double width = (4 + 2 * PAD) * unit, height = (MAX_Y - MIN_Y + 2 * PAD) * unit;
        double arc = unit * 1.1;

        
        g.setFill(Color.rgb(0, 0, 0, 0.35));
        g.fillRoundRect(left + unit * 0.08, top + unit * 0.14, width, height, arc, arc);

        g.setFill(new ImagePattern(wood, 0, 0, wood.getWidth(), wood.getHeight(), false));
        g.fillRoundRect(left, top, width, height, arc, arc);
        g.setFill(Color.rgb(222, 170, 98, 0.42)); 
        g.fillRoundRect(left, top, width, height, arc, arc);

        g.setStroke(Color.rgb(70, 40, 16));
        g.setLineWidth(Math.max(3, unit * 0.1));
        g.strokeRoundRect(left, top, width, height, arc, arc);
        g.setStroke(Color.rgb(255, 225, 170, 0.35));
        g.setLineWidth(1.5);
        g.strokeRoundRect(left + unit * 0.12, top + unit * 0.12, width - unit * 0.24, height - unit * 0.24,
                arc * 0.85, arc * 0.85);
    }

    private void drawLines(GraphicsContext g) {
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);
        double lw = Math.max(2.5, unit * 0.045);
        double off = Math.max(1.2, unit * 0.02);

        
        g.setStroke(Color.rgb(255, 232, 190, 0.45));
        g.setLineWidth(lw);
        for (int[] line : graph.lines()) strokeLine(g, line, off, off);
        g.setStroke(Color.rgb(38, 20, 8, 0.92));
        g.setLineWidth(lw);
        for (int[] line : graph.lines()) strokeLine(g, line, 0, 0);
    }

    private void strokeLine(GraphicsContext g, int[] line, double dx, double dy) {
        Position first = graph.position(line[0]);
        Position last = graph.position(line[line.length - 1]);
        g.strokeLine(px(first.x()) + dx, py(first.y()) + dy, px(last.x()) + dx, py(last.y()) + dy);
    }

    private void drawIntersections(GraphicsContext g) {
        double r = unit * 0.09;
        for (int id = 0; id < graph.size(); id++) {
            Position p = graph.position(id);
            double cx = px(p.x()), cy = py(p.y());
            g.setFill(Color.rgb(255, 232, 190, 0.45));
            g.fillOval(cx - r + 1.5, cy - r + 1.5, 2 * r, 2 * r);
            g.setFill(Color.rgb(44, 24, 10));
            g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
            g.setFill(Color.rgb(20, 10, 4, 0.8));
            g.fillOval(cx - r * 0.65, cy - r * 0.65, r * 1.3, r * 1.3);
        }
    }

    private void drawDestinations(GraphicsContext g) {
        double r = unit * 0.12;
        for (int id : destinations) {
            Position p = graph.position(id);
            double cx = px(p.x()), cy = py(p.y());
            g.setFill(Color.rgb(70, 220, 100, 0.35));
            g.fillOval(cx - unit * 0.24, cy - unit * 0.24, unit * 0.48, unit * 0.48);
            g.setStroke(Color.rgb(40, 190, 80));
            g.setLineWidth(Math.max(2.5, unit * 0.05));
            g.strokeOval(cx - unit * 0.24, cy - unit * 0.24, unit * 0.48, unit * 0.48);
            g.setFill(Color.rgb(60, 230, 100));
            g.fillOval(cx - r * 0.55, cy - r * 0.55, r * 1.1, r * 1.1);
        }
    }

    private void drawPieces(GraphicsContext g) {
        double r = unit * PIECE_RADIUS;
        for (int id = 0; id < graph.size(); id++) {
            Piece piece = board.get(id);
            if (piece == null) continue;
            Position p = graph.position(id);
            double cx = px(p.x()), cy = py(p.y());
            boolean red = piece.owner() == Player.PLAYER_ONE;

            g.setFill(Color.rgb(0, 0, 0, 0.35)); // flat contact shadow
            g.fillOval(cx - r + 2, cy - r + 3, 2 * r, 2 * r);

            g.setFill(red ? Color.rgb(200, 36, 30) : Color.rgb(28, 28, 30));
            g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
            g.setStroke(red ? Color.rgb(110, 14, 12) : Color.rgb(0, 0, 0));
            g.setLineWidth(Math.max(2, unit * 0.04));
            g.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
            g.setStroke(red ? Color.rgb(235, 110, 100) : Color.rgb(95, 95, 100)); 
            g.setLineWidth(Math.max(1.5, unit * 0.025));
            double ri = r * 0.68;
            g.strokeOval(cx - ri, cy - ri, 2 * ri, 2 * ri);
        }
    }

    private void drawSelection(GraphicsContext g) {
        if (selected < 0) return;
        Position p = graph.position(selected);
        double cx = px(p.x()), cy = py(p.y());
        double r = unit * PIECE_RADIUS + unit * 0.05;
        
        for (int i = 4; i >= 1; i--) {
            g.setStroke(Color.rgb(255, 211, 77, 0.12));
            g.setLineWidth(unit * 0.05 * i + Math.max(3.5, unit * 0.07));
            g.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
        }
        g.setStroke(Color.GOLD);
        g.setLineWidth(Math.max(3.5, unit * 0.07));
        g.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
    }
}
