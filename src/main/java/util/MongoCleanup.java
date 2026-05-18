package util;

import org.bson.Document;

public class MongoCleanup {

    public static void deleteUserByEmail(String email) {
        deleteByField("users", "email", email);
    }

    public static void deleteCharacteristicByTitle(String title) {
        deleteByField("characteristics", "title", title);
    }

    public static void deleteSkillByType(String type) {
        deleteByField("soft_skills", "type", type);
    }

    public static void deleteTestByTitle(String title) {
        deleteByField("tests", "title", title);
    }

    private static void deleteByField(String collection, String field, String value) {
        Document result = MongoProvider.getCollection(collection)
                .findOneAndDelete(new Document(field, value));
        if (result != null) {
            System.out.println("MongoDB cleanup: deleted from " + collection
                    + " where " + field + " = " + value);
        } else {
            System.out.println("MongoDB cleanup: not found in " + collection
                    + " where " + field + " = " + value);
        }
    }
}