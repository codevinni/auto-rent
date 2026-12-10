package br.autorent.dto;

import br.autorent.enums.VehicleCategory;
import br.autorent.enums.VehicleStatus;
import br.autorent.model.Vehicle;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * DTO para representação e importação XML/JSON de {@link Vehicle}.
 */
@XmlRootElement(name = "vehicle")
@XmlAccessorType(XmlAccessType.FIELD)
public class VehicleDTO {

	private Long id;
	private String licensePlate;
	private String brand;
	private String model;
	private Integer year;
	private VehicleCategory category;
	private Double dailyPrice;
	private VehicleStatus status;
	private Long agencyId;
	private String agencyName;

	public VehicleDTO() {}

	public static VehicleDTO fromEntity(Vehicle vehicle) {
		
		if (vehicle == null) 
			return null;
		
		VehicleDTO dto = new VehicleDTO();

		dto.setId(vehicle.getId());
		dto.setLicensePlate(vehicle.getLicensePlate());
		dto.setBrand(vehicle.getBrand());
		dto.setModel(vehicle.getModel());
		dto.setYear(vehicle.getYear());
		dto.setCategory(vehicle.getCategory());
		dto.setDailyPrice(vehicle.getDailyPrice());
		dto.setStatus(vehicle.getStatus());

		if (vehicle.getAgency() != null) {
			dto.setAgencyId(vehicle.getAgency().getId());
			dto.setAgencyName(vehicle.getAgency().getName());
		}

		return dto;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getLicensePlate() {
		return licensePlate;
	}

	public void setLicensePlate(String licensePlate) {
		this.licensePlate = licensePlate;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}

	public VehicleCategory getCategory() {
		return category;
	}

	public void setCategory(VehicleCategory category) {
		this.category = category;
	}

	public Double getDailyPrice() {
		return dailyPrice;
	}

	public void setDailyPrice(Double dailyPrice) {
		this.dailyPrice = dailyPrice;
	}

	public VehicleStatus getStatus() {
		return status;
	}

	public void setStatus(VehicleStatus status) {
		this.status = status;
	}

	public Long getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(Long agencyId) {
		this.agencyId = agencyId;
	}

	public String getAgencyName() {
		return agencyName;
	}

	public void setAgencyName(String agencyName) {
		this.agencyName = agencyName;
	}
}