# ☁️ Simulação de Infraestrutura em Nuvem com CloudSim

Simulação de um Data Center virtual utilizando o **CloudSim**, framework de código aberto para modelagem e simulação de infraestruturas e serviços de computação em nuvem, desenvolvido pelo CLOUDS Lab (Universidade de Melbourne).

Projeto realizado como parte dos estudos em **Computação em Nuvem**, aplicando na prática os conceitos de virtualização, provisionamento de recursos sob demanda e tarifação por uso.

---

## 📌 O que este projeto faz

A simulação reproduz, em ambiente controlado, o funcionamento básico de um provedor de nuvem:

1. Inicializa o motor de simulação do CloudSim
2. Cria um **Data Center** virtual, com um Host definido por CPU, RAM, armazenamento e banda
3. Provisiona uma **Máquina Virtual (VM)** dentro desse Data Center
4. Envia uma **tarefa computacional (Cloudlet)** para ser processada na VM
5. Executa a simulação e reporta o resultado: status, tempo de execução e custo simulado

Isso permite testar cenários de alocação de recursos e comportamento de infraestrutura em nuvem **sem custo algum e sem depender de um provedor real** (AWS, Azure, GCP) — a mesma lógica usada por pesquisadores e equipes de engenharia para validar arquiteturas antes de gastar dinheiro de verdade.

---

## 🛠️ Tecnologias utilizadas

- **Java** — linguagem de implementação do CloudSim
- **CloudSim 2.1** — framework de simulação de computação em nuvem ([cloudbus.org/cloudsim](http://www.cloudbus.org/cloudsim/))
- **NetBeans** — IDE utilizada para desenvolvimento e execução

---

## ▶️ Como executar

1. Instale o [JDK](https://jdk.java.net/) e o [NetBeans](https://netbeans.apache.org/)
2. Baixe o pacote do [CloudSim](https://github.com/Cloudslab/cloudsim/releases) (recomendado: versão 2.1 ou 3.0.3, que já vêm com os `.jar` prontos)
3. Crie um projeto Java no NetBeans e adicione o `.jar` do CloudSim em **Libraries**
4. Copie `src/CloudSimExample1.java` para o pacote de código-fonte do projeto
5. Execute o arquivo (**Run File**)

---

## 📊 Resultado da simulação

```
Starting CloudSimExample1...
Initialising...
Starting CloudSim version 2.0
Datacenter_0 is starting...
Broker is starting...
Entities started.
0.0: Broker: Cloud Resource List received with 1 resource(s)
0.0: Broker: Trying to Create VM #0 in Datacenter_0
0.0: Broker: VM #0 has been created in Datacenter #2, Host #0
0.0: Broker: Sending cloudlet 0 to VM #0
400.0: Broker: Cloudlet 0 received
400.0: Broker: All Cloudlets executed. Finishing...
Simulation completed.

========== OUTPUT ==========
Cloudlet ID    STATUS    Data center ID    VM ID    Time    Start Time    Finish Time
    0        SUCCESS        2            0        400        0        400

CloudSimExample1 finished!
BUILD SUCCESSFUL
```

A tarefa (Cloudlet 0) foi processada com sucesso pela VM em **400 unidades de tempo simuladas**, confirmando o funcionamento do provisionamento e da execução na infraestrutura virtual criada.

---

## 💡 O que este projeto demonstra

- Provisionamento de recursos computacionais sob demanda
- Virtualização (criação de VMs sobre um Host físico simulado)
- Execução de cargas de trabalho (workloads) em ambiente de nuvem
- Modelo de tarifação por uso (custo simulado por recurso consumido)

---

## 📚 Referências

- [CloudSim — CLOUDS Lab](http://www.cloudbus.org/cloudsim/)
- [Repositório oficial do CloudSim no GitHub](https://github.com/Cloudslab/cloudsim)
- CALHEIROS, R. N. et al. *CloudSim: a toolkit for modeling and simulation of cloud computing environments and evaluation of resource provisioning algorithms*. Software: Practice and Experience, 2011.
