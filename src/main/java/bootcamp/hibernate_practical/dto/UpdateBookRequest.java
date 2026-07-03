package bootcamp.hibernate_practical.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class UpdateBookRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String author;

    @NotBlank
    private String genre;

    @NotBlank
    private int publicationYear;

    public boolean available;

    public boolean borrowedStatus;
}
