package br.autorent.sessionbeans.interfaces;

import java.util.List;

import br.autorent.enums.VehicleCategory;
import br.autorent.model.AvailabilityInterest;
import jakarta.ejb.Remote;

/**
 * Interface remota EJB para cadastro e consulta de interesses por disponibilidade.
 */
@Remote
public interface IAvailabilityInterest extends ICrudService<AvailabilityInterest> {

	/**
	 * Verifica se existe ao menos um interesse cadastrado para a agência e categoria informadas.
	 *
	 * @param agencyId identificador da agência
	 * @param category categoria do veículo
	 * @return {@code true} se houver interesse cadastrado
	 */
	boolean hasInterest(Long agencyId, VehicleCategory category);

	/**
	 * Lista todos os interesses cadastrados para a agência e categoria informadas.
	 *
	 * @param agencyId identificador da agência
	 * @param category categoria do veículo
	 * @return lista de interesses correspondentes
	 */
	List<AvailabilityInterest> findByAgencyAndCategory(Long agencyId, VehicleCategory category);

	/**
	 * Verifica se o usuário já possui interesse cadastrado para aquela agência e categoria.
	 *
	 * @param userId identificador do cliente
	 * @param agencyId identificador da agência
	 * @param category categoria do veículo
	 * @return {@code true} se o interesse já existir
	 */
	boolean existsForUser(Long userId, Long agencyId, VehicleCategory category);
}