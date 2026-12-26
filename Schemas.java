import devmybits.annotation.NonEmpty;
import devmybits.annotation.NonNull;
import devmybits.annotation.Nullable;
import devmybits.annotation.Schematizable;

/**
 * Représente un schéma textuel structuré sous forme d'URI simplifiée composée d'une autorité
 * et d'une suite de segments clé-valeur.
 * <p>
 * Le format attendu suit la convention {@code schemas://authority/cle1:valeur1/cle2:valeur2}.
 * Cette classe est immuable une fois construite : elle analyse la chaîne fournie à l'instanciation
 * et permet d'interroger l'autorité ainsi que la valeur associée à chaque clé de segment.
 *
 * @author Yoann Meclot (DevMysBits)
 * @since 30/09/2025
 */
public final class Schemas
{
    private final Evaluator<String, Segment> segments = new Evaluators<>();

    private final String schemas;

    private String authority;

    /**
     * Construit une nouvelle instance de {@link Schemas} à partir d'une chaîne respectant la convention
     * {@code schemas://authority/cle:valeur/...}.
     *
     * @param schemas la chaîne brute représentant le schéma à analyser (doit respecter le format {@link Schematizable}).
     * @throws NullPointerException     si {@code schemas} est {@code null} ou ne contient pas la séquence {@code :/}.
     * @throws IllegalArgumentException si la chaîne ne respecte pas la structure {@code ://} attendue lors de l'analyse.
     * @since 30/09/2025
     */
    public Schemas(@Schematizable String schemas)
    {
        if (schemas == null) throw new NullPointerException("Schemas is null");

        int i = schemas.indexOf(':');
        if (schemas.charAt(i + 1) != '/') throw new NullPointerException("Invalid schemas !");

        this.schemas = schemas;
        parse(i);
    }

    /**
     * Retourne la chaîne brute complète représentant ce schéma.
     *
     * @return la chaîne de schéma d'origine (jamais {@code null}).
     * @since 30/09/2025
     */
    @NonNull
    @Override
    public String toString()
    {
        return schemas;
    }

    /**
     * Retourne l'autorité extraite de ce schéma (la partie située entre {@code ://} et le premier {@code /}).
     *
     * @return l'autorité du schéma, ou {@code null} si aucun séparateur {@code /} n'a été trouvé après {@code ://}.
     * @since 30/09/2025
     */
    @Nullable
    public String getAuthority()
    {
        return authority;
    }

    /**
     * Recherche et retourne la valeur du segment associé à la clé spécifiée.
     *
     * @param key la clé du segment à rechercher.
     * @return la valeur correspondante sous forme de chaîne de caractères, ou {@code null} si aucun segment ne correspond à cette clé.
     * @since 30/09/2025
     */
    @Nullable
    public String getSegmentValue(String key)
    {
        Segment segment = segments.evaluate(key);
        if (segment == null) return null;
        return segment.value;
    }

    /**
     * Retourne le nombre total de segments clé-valeur extraits de ce schéma.
     *
     * @return le nombre de segments présents dans ce schéma.
     * @since 30/09/2025
     */
    public int size()
    {
        return segments.length();
    }

    /**
     * Analyse la chaîne {@link #schemas} à partir de l'index du premier caractère {@code ':'}
     * afin d'extraire l'autorité et l'ensemble des segments clé-valeur.
     *
     * @param index l'index du premier caractère {@code ':'} dans la chaîne {@link #schemas}.
     * @throws IllegalArgumentException si la chaîne ne contient pas la séquence complète {@code ://}.
     * @since 30/09/2025
     */
    private void parse(int index)
    {
        int length = schemas.length();
        if (length > index + 2 && schemas.charAt(index + 1) == '/' && schemas.charAt(index + 2) == '/')
        {
            String uri = schemas.substring(index + 3);
            int i = uri.indexOf('/');
            if (i == -1) return;

            authority = uri.substring(0, i);
            if ((i + 1) >= uri.length()) return;

            String data = uri.substring(i + 1);
            int dl = data.length();

            int count = 0;
            while (true) {
                int e = data.indexOf(':');
                int sl = data.indexOf('/');
                if (sl < 0) sl = data.length();

                String key = data.substring(0, e);
                String value = data.substring(++e, sl);

                segments.push(new Segment(key, value));

                count += ++sl;
                if (count >= dl) break;
                data = data.substring(sl);
            }
            return;
        }
        throw new IllegalArgumentException("Invalid schemas !");
    }

    /**
     * Constructeur (pattern Builder) facilitant la création programmatique d'une instance de {@link Schemas}
     * avec le préfixe {@code schemas://}.
     *
     * @since 30/09/2025
     */
    public static final class Builder
    {
        /**
         * Initialise la construction d'un schéma en définissant son autorité.
         *
         * @param authority le nom de l'autorité (ne doit être ni vide ni contenir {@code ':'} ou {@code '/'}).
         * @return une instance de {@link Authority} permettant d'ajouter des segments clé-valeur et de finaliser la construction.
         * @throws IllegalArgumentException si {@code authority} est {@code null}, vide ou contient {@code ':'} ou {@code '/'}.
         * @since 30/09/2025
         */
        public Authority authority(@NonEmpty String authority)
        {
            if (Util.UString.isNull(authority) || authority.contains(":") || authority.contains("/")) throw new IllegalArgumentException("Invalid input. Authority must not have specific characters ':' and '/'.");

            StringBuilder builder = new StringBuilder();
            builder.append("schemas://").append(authority);

            return new Authority(builder);
        }

        /**
         * Étape intermédiaire du {@link Builder} permettant d'ajouter des segments clé-valeur
         * avant de générer l'instance finale de {@link Schemas}.
         *
         * @since 30/09/2025
         */
        public static final class Authority
        {
            private final StringBuilder builder;

            /**
             * Ajoute un segment clé-valeur de type {@code short} au schéma en cours de construction.
             *
             * @param key   la clé du segment (ne doit être ni vide ni contenir {@code ':'} ou {@code '/'}).
             * @param value la valeur {@code short} associée à la clé.
             * @return cette instance d'{@link Authority} pour permettre le chaînage des appels.
             * @throws IllegalArgumentException si {@code key} est {@code null}, vide ou contient {@code ':'} ou {@code '/'}.
             * @since 30/09/2025
             */
            public Authority append(@NonEmpty String key, short value)
            {
                if (invalidInput(key)) throw error("Invalid input. The key must not have specific characters ':' and '/'.");

                builder.append("/").append(key).append(":").append(value);
                return this;
            }

            /**
             * Ajoute un segment clé-valeur de type {@code int} au schéma en cours de construction.
             *
             * @param key   la clé du segment (ne doit être ni vide ni contenir {@code ':'} ou {@code '/'}).
             * @param value la valeur {@code int} associée à la clé.
             * @return cette instance d'{@link Authority} pour permettre le chaînage des appels.
             * @throws IllegalArgumentException si {@code key} est {@code null}, vide ou contient {@code ':'} ou {@code '/'}.
             * @since 30/09/2025
             */
            public Authority append(@NonEmpty String key, int value)
            {
                if (invalidInput(key)) throw error("Invalid input. The key must not have specific characters ':' and '/'.");

                builder.append("/").append(key).append(":").append(value);
                return this;
            }

            /**
             * Ajoute un segment clé-valeur de type {@code long} au schéma en cours de construction.
             *
             * @param key   la clé du segment (ne doit être ni vide ni contenir {@code ':'} ou {@code '/'}).
             * @param value la valeur {@code long} associée à la clé.
             * @return cette instance d'{@link Authority} pour permettre le chaînage des appels.
             * @throws IllegalArgumentException si {@code key} est {@code null}, vide ou contient {@code ':'} ou {@code '/'}.
             * @since 30/09/2025
             */
            public Authority append(@NonEmpty String key, long value)
            {
                if (invalidInput(key)) throw error("Invalid input. The key must not have specific characters ':' and '/'.");

                builder.append("/").append(key).append(":").append(value);
                return this;
            }

            /**
             * Ajoute un segment clé-valeur de type {@code boolean} au schéma en cours de construction.
             *
             * @param key   la clé du segment (ne doit être ni vide ni contenir {@code ':'} ou {@code '/'}).
             * @param value la valeur {@code boolean} associée à la clé.
             * @return cette instance d'{@link Authority} pour permettre le chaînage des appels.
             * @throws IllegalArgumentException si {@code key} est {@code null}, vide ou contient {@code ':'} ou {@code '/'}.
             * @since 30/09/2025
             */
            public Authority append(@NonEmpty String key, boolean value)
            {
                if (invalidInput(key)) throw error("Invalid input. The key must not have specific characters ':' and '/'.");

                builder.append("/").append(key).append(":").append(value);
                return this;
            }

            /**
             * Ajoute un segment clé-valeur de type {@link String} au schéma en cours de construction.
             *
             * @param key   la clé du segment (ne doit être ni vide ni contenir {@code ':'} ou {@code '/'}).
             * @param value la valeur textuelle associée à la clé.
             * @return cette instance d'{@link Authority} pour permettre le chaînage des appels.
             * @throws IllegalArgumentException si {@code key} est {@code null}, vide ou contient {@code ':'} ou {@code '/'}.
             * @since 30/09/2025
             */
            public Authority append(@NonEmpty String key, String value)
            {
                if (invalidInput(key)) throw error("Invalid input. The key must not have specific characters ':' and '/'.");

                builder.append("/").append(key).append(":").append(value);
                return this;
            }

            /**
             * Finalise la construction et retourne l'instance de {@link Schemas} correspondante.
             *
             * @return une nouvelle instance de {@link Schemas} générée à partir des éléments ajoutés.
             * @since 30/09/2025
             */
            public Schemas build()
            {
                return new Schemas(builder.toString());
            }

            /**
             * Vérifie si la chaîne fournie est invalide pour une clé ou une autorité.
             *
             * @param text la chaîne de caractères à valider.
             * @return {@code true} si {@code text} est {@code null}/vide ou contient {@code ':'} ou {@code '/'}, sinon {@code false}.
             * @since 30/09/2025
             */
            private boolean invalidInput(String text)
            {
                return Util.UString.isNull(text) || text.contains(":") || text.contains("/");
            }

            /**
             * Crée une exception {@link IllegalArgumentException} avec le message spécifié.
             *
             * @param message le message détaillant la cause de l'erreur.
             * @return l'instance d'{@link IllegalArgumentException} prête à être levée.
             * @since 30/09/2025
             */
            private IllegalArgumentException error(String message)
            {
                return new IllegalArgumentException(message);
            }

            /**
             * Crée une instance de {@link Authority} liée au {@link StringBuilder} fourni.
             *
             * @param builder le tampon contenant la chaîne de schéma en cours d'assemblage.
             * @since 30/09/2025
             */
            Authority(StringBuilder builder)
            {
                this.builder = builder;
            }
        }
    }

    /**
     * Représente un segment individuel composé d'une paire clé-valeur au sein d'un {@link Schemas}.
     *
     * @since 30/09/2025
     */
    private static final class Segment implements Evaluator.Evaluable<String>
    {
        private final String key;
        private final String value;

        /**
         * Compare la clé de ce segment avec la clé cible recherchée.
         *
         * @param key la clé à comparer (n'est jamais {@code null}).
         * @return {@code true} si la clé de ce segment est identique à celle fournie, sinon {@code false}.
         * @since 30/09/2025
         */
        @Override
        public boolean toEvaluate(@NonNull String key)
        {
            return this.key.equals(key);
        }

        /**
         * Construit un nouveau segment clé-valeur.
         *
         * @param key   la clé identifiant le segment.
         * @param value la valeur associée à la clé.
         * @since 30/09/2025
         */
        Segment(final String key, final String value)
        {
            this.key = key;
            this.value = value;
        }
    }
}
