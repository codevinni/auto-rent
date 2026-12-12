package br.autorent.dto;

/**
 * DTO de entrada para criação de uma locação ou reserva via API REST.
 */
public class RentalRequestDTO {

	private Long userId;
	private Long vehicleId;
	private Long pickupAgencyId;
	private Long returnAgencyId;
	private String pickupDate;
	private String expectedReturnDate;
	private Boolean reservation;

	public RentalRequestDTO() {}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getVehicleId() {
		return vehicleId;
	}

	public void setVehicleId(Long vehicleId) {
		this.vehicleId = vehicleId;
	}

	public Long getPickupAgencyId() {
		return pickupAgencyId;
	}

	public void setPickupAgencyId(Long pickupAgencyId) {
		this.pickupAgencyId = pickupAgencyId;
	}

	public Long getReturnAgencyId() {
		return returnAgencyId;
	}

	public void setReturnAgencyId(Long returnAgencyId) {
		this.returnAgencyId = returnAgencyId;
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

	public Boolean getReservation() {
		return reservation;
	}

	public void setReservation(Boolean reservation) {
		this.reservation = reservation;
	}
}