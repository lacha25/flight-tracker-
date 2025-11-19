package ch.epfl.javions;

/**
 * Classe finale et immuable permettant de calculer le CRC24 (24 bits) d'un message donné
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */


public final class Crc24 {
    /**
     * les 24 bits de poids faible du générateur utilisé pour calculer le CRC24
     */
    public static final int GENERATOR = 0xFFF409;
    private final int[] table;
    private final static int CRC_LENGTH = 24;
    private final static int TABLE_SIZE = 256;
    private final static int BIT_SIZE = 1;

    /**
     * @param generator, int, générateur utilisé pour calculer le CRC24
     */
    public Crc24(int generator) {
        table = buildTable(generator);
    }

    /**
     * Algorithme bit par bit calculant le CRC24 à partir d'un générateur et d'une table d'octets
     * @param generator, int, générateur utilisé pour calculer le CRC24
     * @param byteTable, byte[], table d'octets
     * @return int, CRC24 calculé à partir de generator et byteTable
     */
    private static int crc_bitwise(int generator, byte[] byteTable){
        int[] table = {0,generator};
        int crc = 0;
        for (byte value : byteTable) {
            for (int i = Byte.SIZE - 1; i >= 0 ; i--) {
                int b = Bits.extractUInt(value, i, 1);
                crc = ((crc << BIT_SIZE) | b) ^ table[Bits.extractUInt(crc, CRC_LENGTH - BIT_SIZE, BIT_SIZE)];
            }
        }
        for(int i = 0; i < CRC_LENGTH; ++i){
            crc = (crc << BIT_SIZE) ^ table[Bits.extractUInt(crc, CRC_LENGTH - BIT_SIZE, BIT_SIZE)];
        }
        return Bits.extractUInt(crc, 0, CRC_LENGTH);
    }

    /**
     * Construis une table d'entiers à 256 entrées à partir de la méthode crc_bitwise
     * @param generator, int, générateur utilisé pour calculer le CRC24
     * @return int[], table d'entiers à 256 entrées crée à partir de la méthode crc_bitwise
     */
    private static int[] buildTable(int generator){
        int[] table = new int[TABLE_SIZE];
        for (int i = 0 ; i < table.length ; ++i) table[i]= crc_bitwise(generator, new byte[]{(byte) i});
        return table;
    }

    /**
     * Retourne le CRC24 du tableau passé en paramètre
     * @param bytes, byte[], table d'octets
     * @return int, CRC24 de bytes
     */
    public int crc(byte[] bytes) {
        int crc = 0;
        for (byte aByte : bytes) {
            crc = ((crc << Byte.SIZE) | Byte.toUnsignedInt(aByte)) ^
                    table[Bits.extractUInt(crc, CRC_LENGTH - Byte.SIZE, Byte.SIZE)];
        }
        for (int i = 0; i < CRC_LENGTH / Byte.SIZE; ++i) {
            crc = (crc << Byte.SIZE) ^ table[Bits.extractUInt(crc, CRC_LENGTH - Byte.SIZE, Byte.SIZE)];
        }
        return Bits.extractUInt(crc, 0, CRC_LENGTH);
    }
    }
