package br.autorent.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * Entidade JPA que armazena o histórico de notificações processadas via mensageria JMS.
 */
@Entity
@Table(name = "notification_history_table")
public class NotificationHistory implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(generator = "notification_history_gen", strategy = GenerationType.SEQUENCE)
	@SequenceGenerator(name = "notification_history_gen", sequenceName = "notification_history_seq", allocationSize = 1)
	private Long id;
	private Long userId;
	private String eventType;
	private String message;
	private LocalDateTime createdAt;

	/** Construtor padrão exigido pelo JPA. */
	public NotificationHistory() {}

	/**
	 * Cria um registro de histórico de notificação.
	 *
	 * @param userId identificador do cliente notificado
	 * @param eventType tipo do evento ({@code VEICULO_DISPONIVEL} ou {@code LOCACAO_EM_ATRASO})
	 * @param message texto descritivo da notificação
	 * @param createdAt data e hora do processamento da notificação
	 */
	public NotificationHistory(Long userId, String eventType, String message, LocalDateTime createdAt) {
		this.userId = userId;
		this.eventType = eventType;
		this.message = message;
		this.createdAt = createdAt;
	}

	/** @return identificador único da notificação */
	public Long getId() {
		return id;
	}

	/** @param id identificador único da notificação */
	public void setId(Long id) {
		this.id = id;
	}

	/** @return identificador do cliente notificado */
	public Long getUserId() {
		return userId;
	}

	/** @param userId identificador do cliente notificado */
	public void setUserId(Long userId) {
		this.userId = userId;
	}

	/** @return tipo do evento que originou a notificação */
	public String getEventType() {
		return eventType;
	}

	/** @param eventType tipo do evento que originou a notificação */
	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	/** @return mensagem da notificação */
	public String getMessage() {
		return message;
	}

	/** @param message mensagem da notificação */
	public void setMessage(String message) {
		this.message = message;
	}

	/** @return data e hora em que a notificação foi registrada */
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	/** @param createdAt data e hora em que a notificação foi registrada */
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
