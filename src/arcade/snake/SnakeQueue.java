package arcade.snake;

import java.util.LinkedList;
import java.util.Collections;
import java.util.List;

public class SnakeQueue {

    public static class Segment {
        public final int row;
        public final int col;

        public Segment(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Segment)) return false;
            Segment other = (Segment) obj;
            return this.row == other.row && this.col == other.col;
        }

        @Override
        public int hashCode() {
            return 31 * row + col;
        }
    }

    private final LinkedList<Segment> queue;

    public SnakeQueue() {
        queue = new LinkedList<>();
    }

    public void addHead(int row, int col) {
        queue.addLast(new Segment(row, col));
    }

    public void removeTail() {
        if (!queue.isEmpty()) queue.removeFirst();
    }

    public Segment getHead() {
        return queue.peekLast();
    }

    public Segment getTail() {
        return queue.peekFirst();
    }

    public List<Segment> getSegments() {
        return Collections.unmodifiableList(queue);
    }

    public boolean contains(int row, int col) {
        for (Segment s : queue) {
            if (s.row == row && s.col == col) return true;
        }
        return false;
    }

    public int size() {
        return queue.size();
    }

    public void clear() {
        queue.clear();
    }
}