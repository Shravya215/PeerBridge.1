package com.peerbridge.app.data;

import com.peerbridge.app.model.Peer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Directory of peer mentors available on campus. */
public final class PeerRepository {

    private static final List<Peer> PEERS = Collections.unmodifiableList(Arrays.asList(
            new Peer("Ananya R", "Data Structures", "3rd Year, CSE", 4.9f, 32, 0xFF6D4AFF,
                    new String[]{"Data Structures", "Algorithms", "C++"},
                    "I love helping juniors crack DSA. Let's solve problems step by step together!",
                    new String[]{"Mon", "Wed", "Fri"}),
            new Peer("Rahul K", "DBMS", "4th Year, ISE", 4.8f, 27, 0xFF3D8BFF,
                    new String[]{"DBMS", "SQL", "Normalization"},
                    "Database enthusiast. I can explain joins and normalization with real examples.",
                    new String[]{"Tue", "Thu", "Sat"}),
            new Peer("Meera S", "Operating Systems", "3rd Year, CSE", 4.7f, 19, 0xFFFF7AB6,
                    new String[]{"Operating Systems", "Linux", "Shell"},
                    "Scheduling, deadlocks, memory management - I make OS concepts simple.",
                    new String[]{"Mon", "Thu"}),
            new Peer("Karthik P", "Mobile App Dev", "4th Year, CSE", 4.9f, 41, 0xFF2EB67D,
                    new String[]{"Android", "Java", "Mobile App Dev"},
                    "Built 5 Android apps. Happy to help with lab programs and mini projects.",
                    new String[]{"Wed", "Fri", "Sun"}),
            new Peer("Nidhi M", "Java", "3rd Year, AIML", 4.6f, 15, 0xFFFF9F43,
                    new String[]{"Java", "OOP", "Spring Basics"},
                    "OOP made easy! I teach with diagrams and small coding exercises.",
                    new String[]{"Tue", "Sat"}),
            new Peer("Arjun V", "Mathematics", "2nd Year, ECE", 4.8f, 22, 0xFF8E44AD,
                    new String[]{"Mathematics", "Statistics", "Discrete Maths"},
                    "Maths is about patterns. Let's practise previous-year papers together.",
                    new String[]{"Mon", "Tue", "Fri"}),
            new Peer("Sneha T", "Web Development", "4th Year, CSE", 4.7f, 18, 0xFFE5484D,
                    new String[]{"Web Development", "JavaScript", "React"},
                    "Frontend developer and hackathon winner. Let's build something cool.",
                    new String[]{"Thu", "Sat", "Sun"})
    ));

    private PeerRepository() {
    }

    public static List<Peer> getAll() {
        return PEERS;
    }

    public static Peer get(int index) {
        return PEERS.get(index);
    }

    public static int indexOf(String name) {
        for (int i = 0; i < PEERS.size(); i++) {
            if (PEERS.get(i).name.equals(name)) return i;
        }
        return -1;
    }

    public static List<Peer> search(String query, String subject) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Peer> result = new ArrayList<>();
        for (Peer p : PEERS) {
            boolean matchesQuery = q.isEmpty()
                    || p.name.toLowerCase(Locale.ROOT).contains(q)
                    || p.teaches(q);
            boolean matchesSubject = subject == null || p.teaches(subject.toLowerCase(Locale.ROOT));
            if (matchesQuery && matchesSubject) result.add(p);
        }
        return result;
    }
}
