package br.autorent.sessionbeans.interfaces;

import java.util.List;

import br.autorent.model.NotificationHistory;
import jakarta.ejb.Remote;

/**
 * Interface remota EJB para consulta do histórico de notificações do cliente.
 */
@Remote
public interface INotificationHistory extends ICrudService<NotificationHistory> {

	/**
	 * Lista todas as notificações registradas para um usuário, da mais recente para a mais antiga.
	 *
	 * @param userId identificador do cliente
	 * @return lista de notificações do usuário
	 */
	List<NotificationHistory> findByUser(Long userId);
}
