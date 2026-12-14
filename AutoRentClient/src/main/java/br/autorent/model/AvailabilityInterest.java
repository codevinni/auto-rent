package br.autorent.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import br.autorent.enums.VehicleCategory;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * Entidade JPA que representa o interesse de um cliente em ser avisado
 * quando houver veículo disponível de determinada categoria em uma agência.
 */
@Entity
@Table(name = "availability_interest_table")
public class AvailabilityInterest implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(generator = "availability_interest_gen", strategy = GenerationType.SEQUENCE)
	@SequenceGenerator(name = "availability_interest_gen", sequenceName = "availability_interest_seq", allocationSize = 1)
	private Long id;
	private Long userId;
	private Long agencyId;
	@Enumerated(EnumType.STRING)
	private VehicleCategory category;
	private LocalDate pickupDate;
	private LocalDate expectedReturnDate;
	private LocalDateTime subscriptionDate;

	/** Construtor padrão exigido pelo JPA. */
	public AvailabilityInterest() {}

	/**
	 * Cria um registro de interesse por disponibilidade.
	 *
	 * @param userId identificador do cliente
	 * @param agencyId identificador da agência desejada
	 * @param category categoria desejada
	 * @param pickupDate data prevista de retirada
	 * @param expectedReturnDate data prevista de devolução
	 * @param subscriptionDate data/hora da inscrição
	 */
	public AvailabilityInterest(Long userId, Long agencyId, VehicleCategory category,
			LocalDate pickupDate, LocalDate expectedReturnDate, LocalDateTime subscriptionDate) {
		this.userId = userId;
		this.agencyId = agencyId;
		this.category = category;
		this.pickupDate = pickupDate;
		this.expectedReturnDate = expectedReturnDate;
		this.subscriptionDate = subscriptionDate;
	}

	/** @return identificador único do interesse */
	public Long getId() {
		return id;
	}

	/** @param id identificador único do interesse */
	public void setId(Long id) {
		this.id = id;
	}

	/** @return identificador do cliente */
	public Long getUserId() {
		return userId;
	}

	/** @param userId identificador do cliente */
	public void setUserId(Long userId) {
		this.userId = userId;
	}

	/** @return identificador da agência */
	public Long getAgencyId() {
		return agencyId;
	}

	/** @param agencyId identificador da agência */
	public void setAgencyId(Long agencyId) {
		this.agencyId = agencyId;
	}

	/** @return categoria de veículo desejada */
	public VehicleCategory getCategory() {
		return category;
	}

	/** @param category categoria de veículo desejada */
	public void setCategory(VehicleCategory category) {
		this.category = category;
	}

	/** @return data prevista de retirada */
	public LocalDate getPickupDate() {
		return pickupDate;
	}

	/** @param pickupDate data prevista de retirada */
	public void setPickupDate(LocalDate pickupDate) {
		this.pickupDate = pickupDate;
	}

	/** @return data prevista de devolução */
	public LocalDate getExpectedReturnDate() {
		return expectedReturnDate;
	}

	/** @param expectedReturnDate data prevista de devolução */
	public void setExpectedReturnDate(LocalDate expectedReturnDate) {
		this.expectedReturnDate = expectedReturnDate;
	}

	/** @return data e hora da inscrição */
	public LocalDateTime getSubscriptionDate() {
		return subscriptionDate;
	}

	/** @param subscriptionDate data e hora da inscrição */
	public void setSubscriptionDate(LocalDateTime subscriptionDate) {
		this.subscriptionDate = subscriptionDate;
	}
}
