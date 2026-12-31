package disaster;

public class SortSearchUtil {

    // Bubble Sort by Severity (Descending or hightoloww)
    public static void bubbleSortBySeverityDesc(disaster[] arr, int count) {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (arr[j].getSeverity() < arr[j + 1].getSeverity()) {
                    disaster temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
    }

    // Bubble Sort by ID (Ascending )
    public static void bubbleSortByIdAsc(disaster[] arr, int count) {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (arr[j].getId().compareToIgnoreCase(arr[j + 1].getId()) > 0) {
                    disaster temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
    }

    // Insertion Sort by Affected People (High to Low)
    public static void insertionSortByAffectedDesc(disaster[] arr, int count) {
        for (int i = 1; i < count; i++) {
            disaster key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j].getAffectedPeople() < key.getAffectedPeople()) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    // Insertion Sort by Date (Newest First)
    public static void insertionSortByDateDesc(disaster[] arr, int count) {
        for (int i = 1; i < count; i++) {
            disaster key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j].getDate().compareTo(key.getDate()) < 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    // Linear Search by keyword (returns matching items in a new array)
    public static disaster[] linearSearch(disaster[] arr, int count, String keyword) {
        disaster[] temp = new disaster[count];
        int matchCount = 0;
        String q = keyword.trim().toLowerCase();

        for (int i = 0; i < count; i++) {
            disaster d = arr[i];
            if (d.getId().toLowerCase().contains(q)
                    || d.getType().toLowerCase().contains(q)
                    || d.getCountry().toLowerCase().contains(q)
                    || d.getLocation().toLowerCase().contains(q)
                    || d.getStatus().toLowerCase().contains(q)) {
                temp[matchCount] = d;
                matchCount++;
            }
        }

        disaster[] result = new disaster[matchCount];
        for (int i = 0; i < matchCount; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    // Binary Search by exact ID
    public static disaster binarySearchById(disaster[] arr, int count, String targetId) {
        disaster[] copy = new disaster[count];
        for (int i = 0; i < count; i++) {
            copy[i] = arr[i];
        }
        bubbleSortByIdAsc(copy, count);

        int low = 0;
        int high = count - 1;
        String target = targetId.trim();

        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = copy[mid].getId().compareToIgnoreCase(target);
            if (cmp == 0) {
                return copy[mid];
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }
}