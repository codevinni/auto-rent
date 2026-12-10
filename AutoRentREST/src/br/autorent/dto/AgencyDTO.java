package br.autorent.dto;

import br.autorent.model.Agency;
import br.autorent.utils.Address;

/**
 * DTO para representação de {@link Agency} na API REST.
 */
public class AgencyDTO {

	private Long id;
	private String name;
	private String phoneNumber;
	private String city;
	private String state;
	private String street;
	private String number;
	private String neighborhood;
	private String code;

	public AgencyDTO() {}

	public static AgencyDTO fromEntity(Agency agency) {
		
		if (agency == null) 
			return null;
	
		AgencyDTO dto = new AgencyDTO();
		
		dto.setId(agency.getId());
		dto.setName(agency.getName());
		dto.setPhoneNumber(agency.getPhoneNumber());

		Address addr = agency.getAddress();
		
		if (addr != null) {
			dto.setCity(addr.getCity());
			dto.setState(addr.getState());
			dto.setStreet(addr.getStreet());
			dto.setNumber(addr.getNumber());
			dto.setNeighborhood(addr.getNeighborhood());
			dto.setCode(addr.getCode());
		}
		
		return dto;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getStreet() {
		return street;
	}

	public void setStreet(String street) {
		this.street = street;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getNeighborhood() {
		return neighborhood;
	}

	public void setNeighborhood(String neighborhood) {
		this.neighborhood = neighborhood;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}
}