package disaster;

public class DisasterBST {
    private Node root;

    public DisasterBST() {
        root = null;
    }

    public void clear() {
        root = null;
    }

    public void insert(disaster d) {
        root = insertRec(root, d);
    }

    //insert record
    private Node insertRec(Node curr, disaster d) {
        if (curr == null) {
            return new Node(d);
        }
        int cmp = d.getId().compareToIgnoreCase(curr.data.getId());
        if (cmp < 0) {
            curr.left = insertRec(curr.left, d);
        } else if (cmp > 0) {
            curr.right = insertRec(curr.right, d);
        } else {
            curr.data = d;
        }
        return curr;
    }

     // Search records by ID prefix 
    public String search(String prefix) {
        String[] result = {""};
        searchPrefixRec(root, prefix.trim().toUpperCase(), result);
        if (result[0].equals("")) {
            return null;
        }
        return result[0];
    }

    private void searchPrefixRec(Node curr, String prefix, String[] result) {
        if (curr == null) {
            return;
        }
        String currId = curr.data.getId().toUpperCase();

        // Check left subtree if smaller matching IDs could exist
        if (currId.compareTo(prefix) > 0) {
            searchPrefixRec(curr.left, prefix, result);
        }

        // Check current node
        if (currId.startsWith(prefix)) {
            result[0] = result[0] + curr.data.toString() + "\n";
        }

        // Check right subtree if larger matching IDs could exist
        if (currId.compareTo(prefix) < 0 || currId.startsWith(prefix)) {
            searchPrefixRec(curr.right, prefix, result);
        }
    }
    
    //delete record
    public void delete(String id) {
        root = deleteRec(root, id);
    }

    private Node deleteRec(Node curr, String id) {
        if (curr == null) {
            return null;
        }
        int cmp = id.compareToIgnoreCase(curr.data.getId());
        if (cmp < 0) {
            curr.left = deleteRec(curr.left, id);
        } else if (cmp > 0) {
            curr.right = deleteRec(curr.right, id);
        } else {
            if (curr.left == null) return curr.right;
            if (curr.right == null) return curr.left;
            Node minNode = findMin(curr.right);
            curr.data = minNode.data;
            curr.right = deleteRec(curr.right, minNode.data.getId());
        }
        return curr;
    }

    
    private Node findMin(Node curr) {
        while (curr.left != null) {
            curr = curr.left;
        }
        return curr;
    }
}