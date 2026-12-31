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

    //search record
    public disaster search(String id) {
        return searchRec(root, id);
    }

    private disaster searchRec(Node curr, String id) {
        if (curr == null) {
            return null;
        }
        int cmp = id.compareToIgnoreCase(curr.data.getId());
        if (cmp == 0) {
            return curr.data;
        } else if (cmp < 0) {
            return searchRec(curr.left, id);
        } else {
            return searchRec(curr.right, id);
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