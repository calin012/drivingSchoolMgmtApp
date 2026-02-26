/** Clasa pentru transportul datelor la editarea profilului de student (name, surname, cnp, categorie).
 * @author Constantin Calin
 * @version 07.01.2026
 */


package ro.awj.drivingschool.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class StudentProfileForm {

    @NotBlank
    private String name;

    @NotBlank
    private String surname;

    @NotBlank
    @Pattern(regexp = "\\d{13}", message = "CNP must have 13 digits")
    private String cnp;

    @NotBlank
    private String licenseCategory;

    public StudentProfileForm() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getCnp() { return cnp; }
    public void setCnp(String cnp) { this.cnp = cnp; }

    public String getLicenseCategory() { return licenseCategory; }
    public void setLicenseCategory(String licenseCategory) { this.licenseCategory = licenseCategory; }
}
