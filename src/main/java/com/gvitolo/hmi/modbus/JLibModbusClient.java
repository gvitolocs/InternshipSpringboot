package com.gvitolo.hmi.modbus;

import com.gvitolo.hmi.config.HmiProperties;
import com.gvitolo.hmi.machine.MachineDefinition;
import com.gvitolo.hmi.machine.MachineSensorValues;
import com.intelligt.modbus.jlibmodbus.exception.ModbusIOException;
import com.intelligt.modbus.jlibmodbus.exception.ModbusNumberException;
import com.intelligt.modbus.jlibmodbus.exception.ModbusProtocolException;
import com.intelligt.modbus.jlibmodbus.master.ModbusMaster;
import com.intelligt.modbus.jlibmodbus.master.ModbusMasterFactory;
import com.intelligt.modbus.jlibmodbus.tcp.TcpParameters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Component
@Profile("modbus")
public class JLibModbusClient implements ModbusClient {
    private static final Logger log = LoggerFactory.getLogger(JLibModbusClient.class);

    private final HmiProperties.ModbusProperties properties;

    public JLibModbusClient(HmiProperties properties) {
        this.properties = properties.modbus();
    }

    @Override
    public MachineSensorValues read(MachineDefinition machine) {
        ModbusMaster master = createMaster(machine);
        try {
            master.connect();
            int[] registers = master.readHoldingRegisters(
                    machine.unitId(),
                    machine.holdingRegisterAddress(),
                    machine.holdingRegisterCount()
            );
            boolean[] coils = master.readCoils(
                    machine.unitId(),
                    machine.coilAddress(),
                    machine.coilCount()
            );
            return toSensorValues(machine, registers, coils);
        } catch (ModbusIOException | ModbusNumberException | ModbusProtocolException e) {
            throw new ModbusCommunicationException("Modbus read failed for " + machine.id(), e);
        } finally {
            disconnect(master, machine);
        }
    }

    static MachineSensorValues toSensorValues(MachineDefinition machine, int[] registers, boolean[] coils) {
        if (registers == null || registers.length < machine.holdingRegisterCount()) {
            throw new ModbusCommunicationException("Expected " + machine.holdingRegisterCount()
                    + " holding registers for " + machine.id());
        }
        if (coils == null || coils.length < machine.coilCount()) {
            throw new ModbusCommunicationException("Expected " + machine.coilCount()
                    + " coils for " + machine.id());
        }
        return new MachineSensorValues(
                coils[0],
                coils[1],
                coils[2],
                registers[0] / machine.valueScale(),
                registers[1] / machine.valueScale(),
                false
        );
    }

    private ModbusMaster createMaster(MachineDefinition machine) {
        try {
            TcpParameters tcpParameters = new TcpParameters();
            tcpParameters.setHost(InetAddress.getByName(properties.host()));
            tcpParameters.setPort(machine.port());
            tcpParameters.setKeepAlive(false);
            tcpParameters.setConnectionTimeout(Math.toIntExact(properties.responseTimeout().toMillis()));

            ModbusMaster master = ModbusMasterFactory.createModbusMasterTCP(tcpParameters);
            master.setResponseTimeout(Math.toIntExact(properties.responseTimeout().toMillis()));
            return master;
        } catch (UnknownHostException e) {
            throw new ModbusCommunicationException("Unknown Modbus host: " + properties.host(), e);
        }
    }

    private void disconnect(ModbusMaster master, MachineDefinition machine) {
        if (!master.isConnected()) {
            return;
        }
        try {
            master.disconnect();
        } catch (ModbusIOException e) {
            log.warn("Could not disconnect Modbus client for {}", machine.id(), e);
        }
    }
}
