package sumdu.edu.ua.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookForm {

    @NotBlank(message = "{form.error.title}")
    @Size(max = 255, message = "{form.error.tooLong}")
    private String title;

    @NotBlank(message = "{form.error.author}")
    @Size(max = 255, message = "{form.error.tooLong}")
    private String author;

    @NotNull(message = "{form.error.year}")
    @Min(value = 1, message = "{form.error.year}")
    @Max(value = 2100, message = "{form.error.year}")
    private Integer pubYear;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getPubYear() {
        return pubYear;
    }

    public void setPubYear(Integer pubYear) {
        this.pubYear = pubYear;
    }
}
