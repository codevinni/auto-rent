package autorent.AutoRentGraphQL.dto;

/**
 * Input GraphQL para filtragem opcional de veículos disponíveis.
 */
public class VehicleFilterDTO {

	private Long agencyId;
	private String category;

	public VehicleFilterDTO() {}

	public Long getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(Long agencyId) {
		this.agencyId = agencyId;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}
}