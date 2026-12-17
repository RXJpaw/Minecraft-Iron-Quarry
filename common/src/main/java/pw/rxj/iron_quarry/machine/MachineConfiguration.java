package pw.rxj.iron_quarry.machine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.data.ZComponents;
import pw.rxj.iron_quarry.types.Face;
import pw.rxj.iron_quarry.types.IoState;
import pw.rxj.iron_quarry.util.IndexedMap;
import pw.rxj.iron_quarry.util.IndexedValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MachineConfiguration {
    private final Map<Face, IoState> SidedIoConfig;

    public MachineConfiguration() {
        this.SidedIoConfig = new HashMap<>();
    }
    private MachineConfiguration(Map<Face, IoState> sidedIoConfig) {
        this.SidedIoConfig = sidedIoConfig;
    }
    public static MachineConfiguration empty() {
        return new MachineConfiguration();
    }

    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        return o instanceof MachineConfiguration other && this.SidedIoConfig.equals(other.SidedIoConfig);
    }
    @Override
    public int hashCode() {
        return this.SidedIoConfig.hashCode();
    }

    public void setIoState(Face face, IoState ioState){
        if(ioState.equals(IoState.BLOCKED)) {
            SidedIoConfig.remove(face);
        } else {
            this.SidedIoConfig.put(face, ioState);
        }

        onIoUpdated(face, ioState);
        markDirty();
    }
    public IoState getIoState(Face face) {
        IoState ioState = this.SidedIoConfig.get(face);

        return ioState == null ? IoState.BLOCKED : ioState;
    }
    public Object getLinkedIo(IoState ioState) {
        IndexedValue<Object> ioStateCheck = this.getUsedIoStates().get(ioState);
        if(ioStateCheck == null) return null;

        return ioStateCheck.value;
    }
    public Object getLinkedIo(Face face) {
        return this.getLinkedIo(this.getIoState(face));
    }

    /**
     * This method must be overridden to provide custom implementation.
     * Throws nothing for this to be used as empty state on initialisation.
     */
    public IndexedMap<IoState, Object> getUsedIoStates(){
        return new IndexedMap<>();
    }


    private IndexedValue<List<IoState>> getAvailableIoStatesAndIndex(Face face){
        IndexedMap<IoState, Object> usedIoStates = this.getUsedIoStates();
        if(usedIoStates.size() <= 1) return null;

        IoState ioState = this.getIoState(face);
        IndexedValue<Object> indexedValue = usedIoStates.get(ioState);
        if(indexedValue == null) return null;

        List<IoState> availableIoStates = usedIoStates.keys();
        int ioStateIndex = indexedValue.index;

        return IndexedValue.of(ioStateIndex, availableIoStates);
    }
    public IoState getNextIoState(Face face){
        IndexedValue<List<IoState>> indexedValue = this.getAvailableIoStatesAndIndex(face);
        if(indexedValue == null) return IoState.BLOCKED;

        List<IoState> availableIoStates = indexedValue.value;
        int ioStateIndex = indexedValue.index;

        return ioStateIndex + 1 == availableIoStates.size() ? availableIoStates.get(0) : availableIoStates.get(ioStateIndex + 1);
    }
    public IoState getPreviousIoState(Face face){
        IndexedValue<List<IoState>> indexedValue = this.getAvailableIoStatesAndIndex(face);
        if(indexedValue == null) return IoState.BLOCKED;

        List<IoState> availableIoStates = indexedValue.value;
        int ioStateIndex = indexedValue.index;

        return ioStateIndex == 0 ? availableIoStates.get(availableIoStates.size() - 1) : availableIoStates.get(ioStateIndex - 1);
    }

    public void markDirty(){ }
    public void onIoUpdated(Face face, IoState ioState) { }

   //nbt

    public CompoundTag write() {
        CompoundTag config = new CompoundTag();
        CompoundTag sidedIo = new CompoundTag();

        for(Map.Entry<Face, IoState> entry : SidedIoConfig.entrySet()){
            Face face = entry.getKey();
            IoState ioState = entry.getValue();

            sidedIo.putString(face.getName(), ioState.getName());
        }

        config.put("SidedIo", sidedIo);

        return config;
    }
    public void read(CompoundTag config) {
        Map<Face, IoState> previousSidedIoConfig = Map.copyOf(this.SidedIoConfig);
        CompoundTag sidedIoConfig = config.getCompoundOrEmpty("SidedIo");

        this.SidedIoConfig.clear();

        for (String key : sidedIoConfig.keySet()) {
            Face face = Face.from(key);
            if(face == null) continue;

            String ioName = sidedIoConfig.getStringOr(key, "");
            IoState ioState = IoState.from(ioName);
            if(ioState == null) continue;

            SidedIoConfig.put(face, ioState);
        }

        this.notifyChangedFaces(previousSidedIoConfig);
    }

    //components

    public static final StreamCodec<RegistryFriendlyByteBuf, MachineConfiguration> PACKET_CODEC = StreamCodec.ofMember(MachineConfiguration::write, buf -> new MachineConfiguration(buf).snapshot());
    public static final Codec<MachineConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(Codec.INT.listOf().listOf().fieldOf("sided_io").forGetter(MachineConfiguration::toIntList))
                    .apply(instance, intList -> new MachineConfiguration(intList).snapshot())
    );
    public static final DataComponentType<MachineConfiguration> COMPONENT = ZComponents.register("machine_configuration", (builder) -> builder
            .persistent(CODEC)
            .networkSynchronized(PACKET_CODEC)
            .cacheEncoding());

    private MachineConfiguration(RegistryFriendlyByteBuf buf) {
        this();

        byte ioStates = buf.readByte();
        while (ioStates-- > 0) {
            Face face = Face.from(buf.readByte());
            IoState ioState = IoState.from(buf.readByte());
            if(face == null || ioState == null) continue;

            this.SidedIoConfig.put(face, ioState);
        }
    }
    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeByte(this.SidedIoConfig.size());

        for(Map.Entry<Face, IoState> pair : this.SidedIoConfig.entrySet()){
            buf.writeByte(pair.getKey().getId());
            buf.writeByte(pair.getValue().getId());
        }
    }

    private MachineConfiguration(List<List<Integer>> intList) {
        this();

        for(List<Integer> pairList : intList){
            if(pairList.size() < 2) continue;

            Face face = Face.from(pairList.get(0));
            IoState ioState = IoState.from(pairList.get(1));
            if(face == null || ioState == null) continue;

            this.SidedIoConfig.put(face, ioState);
        }
    }
    private List<List<Integer>> toIntList() {
        return this.SidedIoConfig.entrySet().stream()
                .map(pair -> List.of(
                        pair.getKey().getId(),
                        pair.getValue().getId()))
                .collect(Collectors.toList());
    }

    public void read(@Nullable MachineConfiguration machineConfiguration) {
        if(machineConfiguration == null) return;

        Map<Face, IoState> previousSidedIoConfig = Map.copyOf(this.SidedIoConfig);
        this.SidedIoConfig.clear();
        this.SidedIoConfig.putAll(machineConfiguration.SidedIoConfig);

        this.notifyChangedFaces(previousSidedIoConfig);
    }
    private void notifyChangedFaces(Map<Face, IoState> previousSidedIoConfig) {
        for (Face face : Face.values()) {
            IoState ioState = this.getIoState(face);

            if(!ioState.equals(previousSidedIoConfig.getOrDefault(face, IoState.BLOCKED))) {
                onIoUpdated(face, ioState);
            }
        }
    }
    public MachineConfiguration snapshot() {
        return new MachineConfiguration(Map.copyOf(this.SidedIoConfig));
    }
}
