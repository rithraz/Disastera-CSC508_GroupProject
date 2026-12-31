package disaster;

public class ActionStack {
	
	//for managing record (Combining type of action , disaster data and previous action be made)
    public static class ActionRecord {
        public String actionType;
        public disaster item;
        public String previousStatus;

        public ActionRecord(String actionType, disaster item, String previousStatus) {
            this.actionType = actionType;
            this.item = item;
            this.previousStatus = previousStatus;
        }

        public String toString() {
            return "[" + actionType + "] " + item.getId() + " - "
                    + item.getType() + " (" + item.getCountry() + ")";
        }
    }

    private Node top;
    private int size;

    public ActionStack() {
        top = null;
        size = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

    public void push(ActionRecord record) {
        Node newNode = new Node(record);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public ActionRecord pop() {
        if (isEmpty()) {
            return null;
        }
        ActionRecord temp = top.actionData;
        top = top.next;
        size--;
        return temp;
    }

    public String getHistoryText() {
        if (isEmpty()) {
            return "No actions recorded yet.";
        }
        String text = "";
        Node curr = top;
        while (curr != null) {
            text = text + "- " + curr.actionData.toString() + "\n";
            curr = curr.next;
        }
        return text;
    }
}