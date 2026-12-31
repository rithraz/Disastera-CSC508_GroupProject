package disaster;


public class Node {
	
    public disaster data;
    public ActionStack.ActionRecord actionData;
    public Node next;
    public Node left;
    public Node right;

    // Constructor for Queue and BST
    public Node(disaster data) {
        this.data = data;
        this.actionData = null;
        this.next = null;
        this.left = null;
        this.right = null;
    }

    // Constructor for ActionStack
    public Node(ActionStack.ActionRecord actionData) {
        this.data = null;
        this.actionData = actionData;
        this.next = null;
        this.left = null;
        this.right = null;
    }
    
}
