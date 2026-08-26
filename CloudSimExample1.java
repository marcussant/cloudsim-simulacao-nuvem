package redes;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.Datacenter;
import org.cloudbus.cloudsim.DatacenterBroker;
import org.cloudbus.cloudsim.DatacenterCharacteristics;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.UtilizationModel;
import org.cloudbus.cloudsim.UtilizationModelFull;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.VmAllocationPolicySimple;
import org.cloudbus.cloudsim.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

/**
 * CloudSimExample1
 *
 * Exemplo introdutório de simulação com o CloudSim.
 * Cria um Data Center virtual com um único Host, provisiona
 * uma Máquina Virtual (VM) e envia uma tarefa (Cloudlet)
 * para ser processada nessa VM.
 *
 * Baseado no exemplo oficial do CLOUDS Lab (cloudbus.org/cloudsim).
 * Executado como parte da aula prática de Computação em Nuvem
 * (Unidade 1 - Fundamentos de Computação em Nuvem).
 */
public class CloudSimExample1 {

	/** Lista de máquinas virtuais criadas na simulação. */
	private static List<Vm> vmlist;

	/** Lista de tarefas (cloudlets) submetidas à simulação. */
	private static List<Cloudlet> cloudletList;

	public static void main(String[] args) {

		Log.println("Starting CloudSimExample1...");

		try {
			// Quantidade de usuários da simulação (brokers)
			int num_user = 1;
			Calendar calendar = Calendar.getInstance();
			boolean trace_flag = false; // não gravar eventos em log de trace

			// 1. Inicializa o pacote CloudSim
			CloudSim.init(num_user, calendar, trace_flag);

			// 2. Cria o Data Center (provedor de recursos da nuvem simulada)
			@SuppressWarnings("unused")
			Datacenter datacenter0 = createDatacenter("Datacenter_0");

			// 3. Cria o Broker (responsável por intermediar usuário <-> data center)
			DatacenterBroker broker = createBroker();
			int brokerId = broker.getId();

			// 4. Cria uma máquina virtual (VM)
			vmlist = new ArrayList<Vm>();

			int vmid = 0;
			int mips = 1000;
			long size = 10000; // tamanho do disco da imagem (MB)
			int ram = 512; // memória RAM (MB)
			long bw = 1000; // largura de banda
			int pesNumber = 1; // número de CPUs (cores)
			String vmm = "Xen"; // monitor de máquina virtual (hypervisor)

			Vm vm1 = new Vm(vmid, brokerId, mips, pesNumber, ram, bw, size, vmm,
					new CloudletSchedulerTimeShared());

			vmlist.add(vm1);

			// Envia a lista de VMs para o broker
			broker.submitVmList(vmlist);

			// 5. Cria uma tarefa (Cloudlet) para ser executada na VM
			cloudletList = new ArrayList<Cloudlet>();

			int id = 0;
			long length = 400000; // instruções a processar
			long fileSize = 300; // tamanho do arquivo de entrada
			long outputSize = 300; // tamanho do arquivo de saída
			UtilizationModel utilizationModel = new UtilizationModelFull();

			Cloudlet cloudlet1 = new Cloudlet(id, length, pesNumber, fileSize,
					outputSize, utilizationModel, utilizationModel, utilizationModel);
			cloudlet1.setUserId(brokerId);
			cloudlet1.setVmId(vmid);

			cloudletList.add(cloudlet1);

			// Envia a lista de cloudlets para o broker
			broker.submitCloudletList(cloudletList);

			// 6. Inicia a simulação
			CloudSim.startSimulation();

			CloudSim.stopSimulation();

			// 7. Exibe os resultados obtidos
			List<Cloudlet> newList = broker.getCloudletReceivedList();
			printCloudletList(newList);

			Log.println("CloudSimExample1 finished!");

		} catch (Exception e) {
			e.printStackTrace();
			Log.println("Ocorreu um erro inesperado durante a simulação.");
		}
	}

	/**
	 * Cria o Data Center com um único Host, definindo suas
	 * características de hardware (CPU, RAM, armazenamento, banda)
	 * e a política de precificação simulada.
	 */
	private static Datacenter createDatacenter(String name) {

		// Lista de máquinas físicas (Hosts) do data center
		List<Host> hostList = new ArrayList<Host>();

		// Lista de processadores (Pe = Processing Element) do host
		List<Pe> peList = new ArrayList<Pe>();

		int mips = 1000;

		// Um único núcleo de processamento nesse host
		peList.add(new Pe(0, new PeProvisionerSimple(mips)));

		int hostId = 0;
		int ram = 2048; // memória RAM do host (MB)
		long storage = 1000000; // armazenamento do host (MB)
		int bw = 10000; // largura de banda do host

		hostList.add(
			new Host(
				hostId,
				new RamProvisionerSimple(ram),
				new BwProvisionerSimple(bw),
				storage,
				peList,
				new VmSchedulerTimeShared(peList)
			)
		);

		// Características do data center (arquitetura, SO, custo por hora, etc.)
		String arch = "x86";
		String os = "Linux";
		String vmm = "Xen";
		double time_zone = 10.0;
		double cost = 3.0; // custo simulado por unidade de processamento
		double costPerMem = 0.05;
		double costPerStorage = 0.001;
		double costPerBw = 0.0;
		LinkedList<Storage> storageList = new LinkedList<Storage>();

		DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
				arch, os, vmm, hostList, time_zone, cost, costPerMem,
				costPerStorage, costPerBw);

		Datacenter datacenter = null;
		try {
			datacenter = new Datacenter(name, characteristics,
					new VmAllocationPolicySimple(hostList), storageList, 0);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return datacenter;
	}

	/**
	 * Cria o Broker, entidade que representa o usuário/cliente
	 * da nuvem simulada e intermedia o envio de VMs e cloudlets.
	 */
	private static DatacenterBroker createBroker() {
		DatacenterBroker broker = null;
		try {
			broker = new DatacenterBroker("Broker");
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return broker;
	}

	/**
	 * Imprime, de forma organizada, os resultados de cada
	 * cloudlet processado ao final da simulação.
	 */
	private static void printCloudletList(List<Cloudlet> list) {
		String indent = "    ";
		Log.println();
		Log.println("========== OUTPUT ==========");
		Log.println("Cloudlet ID" + indent + "STATUS" + indent
				+ "Data center ID" + indent + "VM ID" + indent + "Time"
				+ indent + "Start Time" + indent + "Finish Time");

		DecimalFormat dft = new DecimalFormat("###.##");
		for (Cloudlet cloudlet : list) {
			Log.print(indent + cloudlet.getCloudletId() + indent + indent);

			if (cloudlet.getCloudletStatus() == Cloudlet.SUCCESS) {
				Log.print("SUCCESS");

				Log.println(indent + indent + cloudlet.getResourceId()
						+ indent + indent + indent + cloudlet.getVmId()
						+ indent + indent
						+ dft.format(cloudlet.getActualCPUTime()) + indent
						+ indent + dft.format(cloudlet.getExecStartTime())
						+ indent + indent
						+ dft.format(cloudlet.getFinishTime()));
			}
		}
	}
}
