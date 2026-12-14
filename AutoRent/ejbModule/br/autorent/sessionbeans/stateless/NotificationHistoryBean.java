package br.autorent.sessionbeans.stateless;

import java.util.List;

import br.autorent.model.NotificationHistory;
import br.autorent.sessionbeans.interfaces.INotificationHistory;
import jakarta.ejb.Stateless;

/**
 * EJB Stateless para persistência e consulta do histórico de notificações.
 */
@Stateless
public class NotificationHistoryBean extends AbstractCrudBean<NotificationHistory> implements INotificationHistory {

	/** Inicializa o bean com a classe {@link NotificationHistory}. */
	public NotificationHistoryBean() {
		super(NotificationHistory.class);
	}

	/** {@inheritDoc} */
	@Override
	public List<NotificationHistory> findByUser(Long userId) {
		
		String jpql = "SELECT n FROM NotificationHistory n WHERE n.userId = :userId ORDER BY n.createdAt DESC";
		
		return getEntityManager().createQuery(jpql, NotificationHistory.class)
				.setParameter("userId", userId).getResultList();
	}
}
