package chatapp;

public class MessageManager {
    // Parallel arrays tracking data fields across matching indices
    private final String[] sentMessages;
    private final String[] disregardedMessages;
    private final String[] storedMessages;
    private final String[] messageHashes;
    private final String[] messageIDs;
    
    // Auxiliary arrays for tracking complementary record information across indices
    private final String[] recipients;
    private final String[] flags;
    
    private final int capacity;
    private int currentCount;

    public MessageManager(int capacity) {
        this.capacity = capacity;
        this.currentCount = 0;
        
        this.sentMessages = new String[capacity];
        this.disregardedMessages = new String[capacity];
        this.storedMessages = new String[capacity];
        this.messageHashes = new String[capacity];
        this.messageIDs = new String[capacity];
        this.recipients = new String[capacity];
        this.flags = new String[capacity];
    }

    /**
     * Requirement 1: Method to populate arrays with no hard-coded index assignment
     * @param id
     * @param recipient
     * @param text
     * @param flag
     */
    public void addMessage(String id, String recipient, String text, String flag) {
        if (currentCount >= capacity) return;

        messageIDs[currentCount] = id;
        recipients[currentCount] = recipient;
        flags[currentCount] = flag;

        // Generate hash using existing logic structure from Message class
        Message msgUtility = new Message();
        String generatedHash = msgUtility.createMessageHash(id, currentCount + 1, text);
        messageHashes[currentCount] = generatedHash;

        // Sorting clean data out into target requirement arrays
        if ("Sent".equalsIgnoreCase(flag)) {
            sentMessages[currentCount] = text;
        } else if ("Disregard".equalsIgnoreCase(flag)) {
            disregardedMessages[currentCount] = text;
        } else if ("Stored".equalsIgnoreCase(flag)) {
            // Emulating JSON reading from online source/string payload directly into the array element
            storedMessages[currentCount] = "{\"id\":\"" + id + "\", \"hash\":\"" + generatedHash + "\", \"to\":\"" + recipient + "\", \"body\":\"" + text + "\"}";
        }
        
        currentCount++;
    }

    /**
     * Requirement 2a: Display sender/recipient for all stored messages
     * @return 
     */
    public String displayStoredSendersAndRecipients() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < currentCount; i++) {
            if ("Stored".equalsIgnoreCase(flags[i])) {
                sb.append("Message ID: ").append(messageIDs[i])
                  .append(" -> Recipient: ").append(recipients[i]).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Requirement 2b: Display the longest stored message
     * @return 
     */
    public String getLongestMessage() {
        String longest = "";
        for (int i = 0; i < currentCount; i++) {
            String currentText = "";
            if ("Sent".equalsIgnoreCase(flags[i])) currentText = sentMessages[i];
            else if ("Disregard".equalsIgnoreCase(flags[i])) currentText = disregardedMessages[i];
            else if ("Stored".equalsIgnoreCase(flags[i])) {
                // Extracts text out of the mock JSON structure for length evaluation
                currentText = extractBodyFromJSON(storedMessages[i]);
            }

            if (currentText != null && currentText.length() > longest.length()) {
                longest = currentText;
            }
        }
        return longest;
    }

    /**
     * Requirement 2c: Search by message ID and return recipient and message body
     * @param id
     * @return 
     */
    public String searchByMessageID(String id) {
        for (int i = 0; i < currentCount; i++) {
            if (messageIDs[i] != null && messageIDs[i].equals(id)) {
                String body = getRawMessageBody(i);
                return body;
            }
        }
        return "Message ID not found.";
    }

    /**
     * Requirement 2d: Search for all messages stored or sent to a particular recipient
     * @param recipient
     * @return 
     */
    public String searchByRecipient(String recipient) {
        StringBuilder sb = new StringBuilder();
        boolean found = false;
        for (int i = 0; i < currentCount; i++) {
            if (recipients[i] != null && recipients[i].equals(recipient)) {
                if ("Sent".equalsIgnoreCase(flags[i]) || "Stored".equalsIgnoreCase(flags[i])) {
                    sb.append(getRawMessageBody(i)).append(" ");
                    found = true;
                }
            }
        }
        return found ? sb.toString().trim() : "No matching records found.";
    }

    /**
     * Requirement 2e: Delete a message using its hash value
     * @param hash
     * @return 
     */
    public String deleteMessageByHash(String hash) {
        for (int i = 0; i < currentCount; i++) {
            if (messageHashes[i] != null && messageHashes[i].equalsIgnoreCase(hash)) {
                String body = getRawMessageBody(i);
                
                sentMessages[i] = null;
                disregardedMessages[i] = null;
                storedMessages[i] = null;
                messageHashes[i] = null;
                messageIDs[i] = null;
                recipients[i] = null;
                flags[i] = null;
                
                return "Message: \"" + body + "\" successfully deleted.";
            }
        }
        return "Hash not found.";
    }

    /**
     * Requirement 2f: Display comprehensive application report
     * @return 
     */
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SYSTEM MESSAGE REPORT ===\n");
        for (int i = 0; i < currentCount; i++) {
            if (messageIDs[i] != null) {
                sb.append("Message Hash: ").append(messageHashes[i]).append("\n")
                  .append("Recipient: ").append(recipients[i]).append("\n")
                  .append("Message: \"").append(getRawMessageBody(i)).append("\"\n")
                  .append("-----------------------------\n");
            }
        }
        return sb.toString();
    }

    // Helper utilities to parse JSON or grab dynamic text fields uniformly
    private String getRawMessageBody(int index) {
        if ("Sent".equalsIgnoreCase(flags[index])) return sentMessages[index];
        if ("Disregard".equalsIgnoreCase(flags[index])) return disregardedMessages[index];
        if ("Stored".equalsIgnoreCase(flags[index])) return extractBodyFromJSON(storedMessages[index]);
        return "";
    }

    private String extractBodyFromJSON(String json) {
        if(json == null || !json.contains("\"body\":\"")) return "";
        int start = json.indexOf("\"body\":\"") + 8;
        int end = json.lastIndexOf("\"}");
        return json.substring(start, end);
    }

    // Getters for testing assertions
    public String[] getSentMessages() { return sentMessages; }
    public String[] getMessageHashes() { return messageHashes; }
}
