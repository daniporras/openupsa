package openupsa;

/** Public profile of a researcher. National ID, birth date and phone are left out on purpose. */
public record Researcher(String firstName, String lastName, String email,
                         String orcid, String scopusId, String researcherId) {
}
