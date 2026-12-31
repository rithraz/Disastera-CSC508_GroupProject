package disaster;

//singly linked list
public class disasterQueue {
    private Node front;
    private Node rear;
    private int size;

    //constructor
    public disasterQueue() {
        front = null;
        rear = null;
        size = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    public void enqueue(disaster d) {
        Node newNode = new Node(d);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public disaster dequeue() {
        if (isEmpty()) {
            return null;
        }
        disaster temp = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return temp;
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    public String getQueueSummary() {
        if (isEmpty()) {
            return "Dispatch queue is empty.";
        }
        String text = "";
        Node curr = front;
        int pos = 1;
        while (curr != null) {
            text = text + pos + ". " + curr.data.toString() + "\n";
            pos++;
            curr = curr.next;
        }
        return text;
    }
}