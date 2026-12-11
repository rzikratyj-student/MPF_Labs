package sumdu.edu.ua.core.domain;

public class PageRequest {

    public static final int MAX_SIZE = 100;

    private final int page;
    private final int size;
    private final String sort;
    private final boolean desc;

    public PageRequest(int page, int size) {
        this(page, size, "id", true);
    }

    public PageRequest(int page, int size, String sort, boolean desc) {
        this.page = page;
        this.size = size;
        this.sort = sort;
        this.desc = desc;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public String getSort() {
        return sort;
    }

    public boolean isDesc() {
        return desc;
    }

    public int getOffset() {
        return page * size;
    }
}
