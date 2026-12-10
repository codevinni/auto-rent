package br.autorent.dto;

import br.autorent.model.Rental;

/**
 * DTO para representação de {@link Rental} na API REST.
 */
public class RentalDTO {

	private Long id;
	private Long userId;
	private String userName;
	private Long vehicleId;
	private String vehicleLicensePlate;
	private String vehicleModel;
	private Long pickupAgencyId;
	private String pickupAgencyName;
	private Long returnAgencyId;
	private String returnAgencyName;
	private String pickupDate;
	private String expectedReturnDate;
	private String returnDate;
	private String status;
	private Double totalPrice;

	public RentalDTO() {}

	public static RentalDTO fromEntity(Rental rental) {
		
		if (rental == null)
			return null;
		
		RentalDTO dto = new RentalDTO();
		
		dto.setId(rental.getId());
		dto.setStatus(rental.getStatus() != null ? rental.getStatus().name() : null);
		dto.setTotalPrice(rental.getTotalPrice());
		dto.setPickupDate(rental.getPickupDate() != null ? rental.getPickupDate().toString() : null);
		dto.setExpectedReturnDate(rental.getExpectedReturnDate() != null ? rental.getExpectedReturnDate().toString() : null);
		dto.setReturnDate(rental.getReturnDate() != null ? rental.getReturnDate().toString() : null);

		if (rental.getUser() != null) {
			dto.setUserId(rental.getUser().getId());
			dto.setUserName(rental.getUser().getName());
		}
		
		if (rental.getVehicle() != null) {
			dto.setVehicleId(rental.getVehicle().getId());
			dto.setVehicleLicensePlate(rental.getVehicle().getLicensePlate());
			dto.setVehicleModel(rental.getVehicle().getModel());
		}
		
		if (rental.getPickupAgency() != null) {
			dto.setPickupAgencyId(rental.getPickupAgency().getId());
			dto.setPickupAgencyName(rental.getPickupAgency().getName());
		}
		
		if (rental.getReturnAgency() != null) {
			dto.setReturnAgencyId(rental.getReturnAgency().getId());
			dto.setReturnAgencyName(rental.getReturnAgency().getName());
		}
		
		return dto;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Long getVehicleId() {
		return vehicleId;
	}

	public void setVehicleId(Long vehicleId) {
		this.vehicleId = vehicleId;
	}

	public String getVehicleLicensePlate() {
		return vehicleLicensePlate;
	}

	public void setVehicleLicensePlate(String vehicleLicensePlate) {
		this.vehicleLicensePlate = vehicleLicensePlate;
	}

	public String getVehicleModel() {
		return vehicleModel;
	}

	public void setVehicleModel(String vehicleModel) {
		this.vehicleModel = vehicleModel;
	}

	public Long getPickupAgencyId() {
		return pickupAgencyId;
	}

	public void setPickupAgencyId(Long pickupAgencyId) {
		this.pickupAgencyId = pickupAgencyId;
	}

	public String getPickupAgencyName() {
		return pickupAgencyName;
	}

	public void setPickupAgencyName(String pickupAgencyName) {
		this.pickupAgencyName = pickupAgencyName;
	}

	public Long getReturnAgencyId() {
		return returnAgencyId;
	}

	public void setReturnAgencyId(Long returnAgencyId) {
		this.returnAgencyId = returnAgencyId;
	}

	public String getReturnAgencyName() {
		return returnAgencyName;
	}

	public void setReturnAgencyName(String returnAgencyName) {
		this.returnAgencyName = returnAgencyName;
	}

	public String getPickupDate() {
		return pickupDate;
	}

	public void setPickupDate(String pickupDate) {
		this.pickupDate = pickupDate;
	}

	public String getExpectedReturnDate() {
		return expectedReturnDate;
	}

	public void setExpectedReturnDate(String expectedReturnDate) {
		this.expectedReturnDate = expectedReturnDate;
	}

	public String getReturnDate() {
		return returnDate;
	}

	public void setReturnDate(String returnDate) {
		this.returnDate = returnDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Double getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(Double totalPrice) {
		this.totalPrice = totalPrice;
	}
}