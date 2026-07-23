package com.gvitolo.hmi.modbus;

import com.gvitolo.hmi.machine.MachineDefinition;
import com.gvitolo.hmi.machine.MachineSensorValues;

public interface ModbusClient {
    MachineSensorValues read(MachineDefinition machine);
}
