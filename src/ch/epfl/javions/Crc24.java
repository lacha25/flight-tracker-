package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

    /**
     * Classe finale et immuable permet de calculer le CRC24 (24 bits) d'un message donné
     */
    public final class Crc24 {
        private final static int BYTE_SIZE = 8;
        public static final int GENERATOR = 0xFFF409;
        private final int[] table;
        private final static int CRC_N = 24;
        private final static int TABLE_SIZE = 256;

        /**
         *
         * @param generator, int, générateur utilisé pour calculer le CRC24
         */
        public Crc24(int generator) {
            table = buildTable(generator);
        }

        /**
         *
         * Algorithme bit par bit calculant le CRC24 à partir d'un générateur et d'une table d'octets
         * @param generator, int, générateur utilisé pour calculer le CRC24
         * @param byteTable, byte[], table d'octets
         * @return int, CRC24 calculé à partir de generator et byteTable
         */
        private static int crc_bitwise(int generator, byte[] byteTable){
            int[] table = {0,generator};
            int crc = 0;
            for (byte value : byteTable) {
                for (int i = BYTE_SIZE - 1; i >= 0 ; i--) {
                    int b = Bits.extractUInt(value, i, 1);
                    crc = ((crc << 1) | b) ^ table[Bits.extractUInt(crc, CRC_N - 1, 1)];
                }
            }
            for(int i = 0 ; i < CRC_N ; ++i) crc = (crc << 1) ^ table[Bits.extractUInt(crc, CRC_N - 1, 1)];
            return Bits.extractUInt(crc, 0, CRC_N);
        }

        /**
         *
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
         *
         * Retourne le CRC24 du tableau passé en paramètre
         * @param bytes, byte[], table d'octets
         * @return int, CRC24 de bytes
         */
        public int crc(byte[] bytes) {
            int crc = 0;
            for (int i = 0; i < bytes.length; ++i) {
                crc = ((crc << BYTE_SIZE) | Byte.toUnsignedInt(bytes[i])) ^ table[Bits.extractUInt(crc, CRC_N - BYTE_SIZE, BYTE_SIZE)];
            }
            for (int i = 0; i < CRC_N / BYTE_SIZE; ++i) {
                crc = (crc << BYTE_SIZE) ^ table[Bits.extractUInt(crc, CRC_N - BYTE_SIZE, BYTE_SIZE)];
            }
            return Bits.extractUInt(crc, 0, CRC_N);
        }
    }
