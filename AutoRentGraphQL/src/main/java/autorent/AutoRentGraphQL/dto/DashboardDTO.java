package autorent.AutoRentGraphQL.dto;

/**
 * Objeto de resposta com as métricas agregadas da frota para a query {@code fleetDashboard}.
 */
public class DashboardDTO {

	private int totalVehicles;
	private int totalAvailable;
	private int totalRented;
	private int totalReserved;
	private int totalInMaintenance;

	public DashboardDTO() {}

	/**
	 * Cria uma instância de dashboard com os totais da frota.
	 *
	 * @param totalVehicles total de veículos cadastrados
	 * @param totalAvailable total de veículos disponíveis
	 * @param totalRented total de veículos alugados
	 * @param totalReserved total de veículos reservados
	 * @param totalInMaintenance total de veículos em manutenção
	 */
	public DashboardDTO(int totalVehicles, int totalAvailable, int totalRented,
			int totalReserved, int totalInMaintenance) {
		this.totalVehicles = totalVehicles;
		this.totalAvailable = totalAvailable;
		this.totalRented = totalRented;
		this.totalReserved = totalReserved;
		this.totalInMaintenance = totalInMaintenance;
	}

	public int getTotalVehicles() {
		return totalVehicles;
	}

	public void setTotalVehicles(int totalVehicles) {
		this.totalVehicles = totalVehicles;
	}

	public int getTotalAvailable() {
		return totalAvailable;
	}

	public void setTotalAvailable(int totalAvailable) {
		this.totalAvailable = totalAvailable;
	}

	public int getTotalRented() {
		return totalRented;
	}

	public void setTotalRented(int totalRented) {
		this.totalRented = totalRented;
	}

	public int getTotalReserved() {
		return totalReserved;
	}

	public void setTotalReserved(int totalReserved) {
		this.totalReserved = totalReserved;
	}

	public int getTotalInMaintenance() {
		return totalInMaintenance;
	}

	public void setTotalInMaintenance(int totalInMaintenance) {
		this.totalInMaintenance = totalInMaintenance;
	}
}