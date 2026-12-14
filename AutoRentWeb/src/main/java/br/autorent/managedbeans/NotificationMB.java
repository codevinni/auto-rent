package br.autorent.managedbeans;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import br.autorent.enums.VehicleCategory;
import br.autorent.model.AvailabilityInterest;
import br.autorent.model.NotificationHistory;
import br.autorent.sessionbeans.interfaces.IAvailabilityInterest;
import br.autorent.sessionbeans.interfaces.INotificationHistory;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Managed Bean JSF para registro de interesse por disponibilidade e exibição das notificações do cliente.
 */
@Named("notificationMB")
@RequestScoped
public class NotificationMB implements Serializable {

	private static final long serialVersionUID = 1L;

	@EJB
	private IAvailabilityInterest interestBean;

	@EJB
	private INotificationHistory historyBean;

	@Inject
	private AuthMB authMB;

	private List<NotificationHistory> notifications;

	/** Construtor padrão. */
	public NotificationMB() {}

	/**
	 * Registra o interesse do usuário logado para a agência e categoria do veículo selecionado.
	 *
	 * @param agencyId identificador da agência do veículo
	 * @param category categoria do veículo
	 * @return redirecionamento para login caso não autenticado, ou {@code null} permanecendo na página
	 */
	public String registerInterest(Long agencyId, VehicleCategory category) {
		
		FacesContext context = FacesContext.getCurrentInstance();

		if (authMB == null || !authMB.isAuthenticated() || authMB.getLoggedUser() == null) {
			
			context.getExternalContext().getFlash().setKeepMessages(true);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Você precisa estar logado para registrar interesse em um veículo.", null));
			
			return "login.xhtml?faces-redirect=true";
		}

		Long userId = authMB.getLoggedUser().getId();

		if (interestBean.existsForUser(userId, agencyId, category)) {
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Você já possui interesse cadastrado para a categoria " + category.getDescription() + " nesta agência.", null));
			return null;
		}

		AvailabilityInterest interest = new AvailabilityInterest(
				userId,
				agencyId,
				category,
				LocalDate.now(),
				LocalDate.now().plusDays(1),
				LocalDateTime.now()
		);

		interestBean.create(interest);

		context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
				"Interesse registrado! Você será avisado quando um veículo da categoria " + category.getDescription() + " ficar disponível nesta agência.", null));
		return null;
	}

	/**
	 * Retorna as notificações registradas para o cliente autenticado.
	 *
	 * @return lista de notificações ou lista vazia
	 */
	public List<NotificationHistory> getNotifications() {
		
		if (notifications == null) {
			
			if (authMB != null && authMB.isAuthenticated() && authMB.getLoggedUser() != null) 
				notifications = historyBean.findByUser(authMB.getLoggedUser().getId());
			else 
				notifications = Collections.emptyList();
			
		}
		
		return notifications;
	}

	/**
	 * Retorna a quantidade total de notificações do cliente autenticado.
	 *
	 * @return total de notificações
	 */
	public int getNotificationCount() {
		return getNotifications().size();
	}
}
