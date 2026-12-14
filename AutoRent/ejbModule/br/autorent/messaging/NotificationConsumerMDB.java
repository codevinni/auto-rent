package br.autorent.messaging;

import java.time.LocalDateTime;
import java.util.List;

import br.autorent.enums.VehicleCategory;
import br.autorent.model.AvailabilityInterest;
import br.autorent.model.NotificationHistory;
import br.autorent.sessionbeans.interfaces.IAvailabilityInterest;
import br.autorent.sessionbeans.interfaces.INotificationHistory;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.EJB;
import jakarta.ejb.MessageDriven;
import jakarta.jms.MapMessage;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;

/**
 * Consumidor JMS (Message-Driven Bean) responsável por processar notificações assíncronas,
 * registrá-las na tabela de histórico e simular o envio ao usuário via log no console.
 */
@MessageDriven(activationConfig = {
		@ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/AutoRentNotifications"),
		@ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue")
})
public class NotificationConsumerMDB implements MessageListener {

	@EJB
	private IAvailabilityInterest interestBean;

	@EJB
	private INotificationHistory historyBean;

	/**
	 * Processa cada mensagem recebida na fila de notificações.
	 *
	 * @param message mensagem JMS recebida
	 */
	@Override
	public void onMessage(Message message) {
		
		if (!(message instanceof MapMessage map)) 
			return;
		
		try {
			
			String eventType = map.getString("tipoEvento");

			if ("VEICULO_DISPONIVEL".equals(eventType)) {
				processVehicleAvailable(map);
			} else if ("LOCACAO_EM_ATRASO".equals(eventType)) {
				processRentalOverdue(map);
			}
			
		} catch (Exception e) {
			System.err.println("[JMS Consumidor] Erro ao processar mensagem: " + e.getMessage());
		}
	}

	private void processVehicleAvailable(MapMessage map) throws Exception {
		
		long agencyId = map.getLong("agenciaId");
		String agencyName = map.getString("agenciaNome");
		String categoryName = map.getString("categoria");
		String brand = map.getString("marca");
		String model = map.getString("modelo");
		String plate = map.getString("placa");

		VehicleCategory category = VehicleCategory.valueOf(categoryName);
		List<AvailabilityInterest> interests = interestBean.findByAgencyAndCategory(agencyId, category);

		String text = brand + " " + model + " [" + plate + "] disponível na agência " + agencyName + ".";

		for (AvailabilityInterest interest : interests) {
			
			NotificationHistory history = new NotificationHistory(
					interest.getUserId(),
					"VEICULO_DISPONIVEL",
					text,
					LocalDateTime.now()
			);
			
			historyBean.create(history);
			System.out.println("[NOTIFICAÇÃO JMS - DISPONIBILIDADE] Usuário #" + interest.getUserId() + " -> " + text);
		}
	}

	private void processRentalOverdue(MapMessage map) throws Exception {
		
		long userId = map.getLong("usuarioId");
		long rentalId = map.getLong("locacaoId");
		String plate = map.getString("placa");
		String expectedDate = map.getString("dataPrevDevolucao");
		long overdueDays = map.getLong("diasEmAtraso");

		String text = "Locação #" + rentalId + " em atraso há " + overdueDays
				+ " dia(s) - Veículo [" + plate + "] (devolução prevista: " + expectedDate + ").";

		NotificationHistory history = new NotificationHistory(
				userId,
				"LOCACAO_EM_ATRASO",
				text,
				LocalDateTime.now()
		);
		
		historyBean.create(history);
		System.out.println("[NOTIFICAÇÃO JMS - ATRASO] Usuário #" + userId + " -> " + text);
	}
}
