import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.StdOut;
import edu.princeton.cs.algs4.SET;

public class BoggleSolver {
    private final Node root;

    private static class Node {
        boolean isWord;
        Node[] next = new Node[26];
    }

    public BoggleSolver(String[] dictionary) {
        if (dictionary == null) throw new IllegalArgumentException();
        root = new Node();
        for (String word : dictionary) {
            if (word != null && word.length() >= 3) {
                Node node = root;
                for (char c : word.toCharArray()) {
                    int i = c - 'A';
                    if (i < 0 || i >= 26) break;
                    if (node.next[i] == null) node.next[i] = new Node();
                    node = node.next[i];
                }
                node.isWord = true;
            }
        }
    }

    public Iterable<String> getAllValidWords(BoggleBoard board) {
        if (board == null) throw new IllegalArgumentException();
        SET<String> validWords = new SET<>();
        int rows = board.rows();
        int cols = board.cols();
        boolean[][] visited = new boolean[rows][cols];
        StringBuilder prefix = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                dfs(board, i, j, prefix, visited, root, validWords);
            }
        }
        return validWords;
    }

    private void dfs(BoggleBoard board, int i, int j, StringBuilder prefix, boolean[][] visited, Node node, SET<String> validWords) {
        if (i < 0 || i >= board.rows() || j < 0 || j >= board.cols() || visited[i][j]) return;

        char letter = board.getLetter(i, j);
        int idx = letter - 'A';
        if (idx < 0 || idx >= 26 || node.next[idx] == null) return;

        int len = prefix.length();
        visited[i][j] = true;

        if (letter == 'Q') {
            // Handle 'Q' as "QU"
            Node qNode = node.next[idx];
            prefix.append("QU");
            int uIdx = 'U' - 'A';
            if (qNode.next[uIdx] == null) {
                visited[i][j] = false;
                prefix.setLength(len);
                return;
            }
            node = qNode.next[uIdx];
        } else {
            prefix.append(letter);
            node = node.next[idx];
        }

        String word = prefix.toString();
        if (word.length() >= 3 && node.isWord) validWords.add(word);

        // Explore all 8 adjacent cells
        for (int di = -1; di <= 1; di++) {
            for (int dj = -1; dj <= 1; dj++) {
                if (di != 0 || dj != 0) {
                    dfs(board, i + di, j + dj, prefix, visited, node, validWords);
                }
            }
        }

        visited[i][j] = false;
        prefix.setLength(len);
    }

    public int scoreOf(String word) {
        if (word == null || !contains(word)) return 0;
        int len = word.length();
        if (len < 3) return 0;
        if (len <= 4) return 1;
        if (len == 5) return 2;
        if (len == 6) return 3;
        if (len == 7) return 5;
        return 11;
    }

    private boolean contains(String word) {
        Node node = root;
        for (char c : word.toCharArray()) {
            int i = c - 'A';
            if (i < 0 || i >= 26 || node.next[i] == null) return false;
            node = node.next[i];
        }
        return node.isWord;
    }

    public static void main(String[] args) {
        In in = new In(args[0]);
        String[] dictionary = in.readAllStrings();
        BoggleSolver solver = new BoggleSolver(dictionary);
        BoggleBoard board = new BoggleBoard(args[1]);
        for (String word : solver.getAllValidWords(board)) {
            StdOut.println(word + ": " + solver.scoreOf(word));
        }
    }
}
