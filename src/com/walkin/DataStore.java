package com.walkin;

import com.walkin.model.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory data store — all jobs, zones, users live here.
 * To use a real database, replace the lists with JDBC queries.
 */
public class DataStore {

    public final List<Job>  jobs  = new CopyOnWriteArrayList<>();
    public final List<Zone> zones = new CopyOnWriteArrayList<>();
    public final List<User> users = new CopyOnWriteArrayList<>();

    private final Map<Long, Set<Long>> savedMap = new ConcurrentHashMap<>();
    private final Map<Long, Set<Long>> goingMap = new ConcurrentHashMap<>();

    private final AtomicLong jobSeq  = new AtomicLong(100);
    private final AtomicLong userSeq = new AtomicLong(10);

    public static final String ADMIN_SECRET = "WALKIN2024";

    public DataStore() { seed(); }

    // ─── Seed Data ───────────────────────────────────────────────
    private void seed() {
        // Zones
        zones.add(new Zone(1L,"Kakkanad",  10.0159,76.3419,5,true, "Infopark & IT corridor",    "#f59e0b"));
        zones.add(new Zone(2L,"Ernakulam", 9.9816, 76.2999,3,true, "MG Road & city centre",     "#0ea5e9"));
        zones.add(new Zone(3L,"Edapally",  10.0211,76.3086,2,false,"Lulu Mall & NH bypass",     "#a855f7"));
        zones.add(new Zone(4L,"Aluva",     10.1004,76.3570,4,false,"Industrial & logistics hub","#22c55e"));

        // Demo users
        User arjun = new User(1L,"Arjun Menon","arjun@demo.com","demo123","USER","Kakkanad, Kochi","2026-04-01");
        arjun.skills = Arrays.asList("Customer Service","Data Entry","MS Office","English");
        arjun.maxDistance = 5;

        User priya = new User(2L,"Priya Nair","priya@demo.com","demo123","USER","Ernakulam","2026-04-15");
        priya.skills = Arrays.asList("Banking","Tally","English","Communication");
        priya.maxDistance = 8;

        User admin = new User(3L,"Admin","admin@walkin.in","Admin@2024","ADMIN","Kochi","2026-01-01");
        users.addAll(Arrays.asList(arjun, priya, admin));

        // Active jobs
        addSeed(1L,1,"IB","Infosys BPM","Customer Support Associate",
            "Infopark Phase 1, Kakkanad",1.2,"₹18,000 – 22,000 / mo","Full Time",
            list("2026-05-28","2026-05-29","2026-05-30"),"2026-05-30","9:00 AM – 4:00 PM",
            list("Resume (2 printed copies)","Aadhar Card (original + photocopy)",
                 "PAN Card","10th & 12th Marksheets","Graduation Certificate","Passport Photo (2 copies)"),
            "Immediate openings for voice and non-voice customer support. Freshers and experienced welcome. "+
            "Excellent English communication mandatory. On-spot offer letters for shortlisted candidates.",
            847,142,87,true,false,"Formal",true,50,12,"2026-05-25","BPO / Customer Service",
            4.1,"on-par",false,"Speak clearly. Expect a mock call simulation. Dress strictly formal.");

        addSeed(2L,2,"FB","Federal Bank","Junior Associate",
            "MG Road, Ernakulam",2.8,"₹20,000 – 25,000 / mo","Full Time",
            list("2026-05-28","2026-05-29"),"2026-05-29","10:00 AM – 2:00 PM",
            list("Updated Resume","Aadhar Card","PAN Card",
                 "Degree Certificate (original)","Bank Statement (last 6 months)","Experience Letters (if any)"),
            "Walk-in drive for Junior Associates. Graduation in any stream eligible. "+
            "Banking experience preferred. Strong English and Malayalam communication essential.",
            623,89,72,true,false,"Formal",false,30,8,"2026-05-24","Banking / Finance",
            4.4,"above",false,"Know basic banking terms. Be ready for a written reasoning + English test.");

        addSeed(3L,1,"WL","Wipro Ltd","Process Associate",
            "Infopark Phase 2, Kakkanad",1.8,"₹16,000 – 19,000 / mo","Full Time",
            list("2026-05-29","2026-05-30","2026-05-31"),"2026-05-31","9:30 AM – 5:00 PM",
            list("Updated Resume","Aadhar Card","PAN Card",
                 "All Semester Marksheets","Previous Offer Letters","Relieving Letter (if applicable)"),
            "Hiring for data processing and back-office operations. Typing speed 30+ WPM required. "+
            "Night shift allowance Rs.2,500/mo. Immediate joiners preferred.",
            512,67,81,true,false,"Smart Casual",false,40,21,"2026-05-25","IT / Operations",
            3.9,"on-par",false,"Practice typing at keybr.com. Min 30 WPM with 95% accuracy.");

        addSeed(4L,2,"HB","HDFC Bank","Personal Banker (Sales)",
            "Palarivattom, Ernakulam",3.5,"₹15,000 – 18,000 + incentives","Full Time",
            list("2026-05-28"),"2026-05-28","11:00 AM – 3:00 PM",
            list("Resume","Aadhar Card","2 Passport Photos",
                 "10th / 12th Certificate","Driving Licence (mandatory)","Two-Wheeler RC Book"),
            "Urgent requirement for Personal Bankers. Target-based incentives up to Rs.30,000/mo. "+
            "Own two-wheeler and valid driving licence mandatory.",
            389,45,55,true,false,"Formal",true,20,3,"2026-05-26","Sales / Marketing",
            3.7,"below",true,"Be ready to pitch a financial product on the spot.");

        addSeed(5L,3,"AI","Amazon India","Warehouse Associate",
            "Nettoor, Aluva (Edapally Zone)",4.2,"₹14,000 – 17,000 / mo","Full Time / Part Time",
            list("2026-05-30","2026-05-31"),"2026-05-31","8:00 AM – 1:00 PM",
            list("Aadhar Card (original + copy)","PAN Card",
                 "Resume (optional)","Bank Passbook / Cancelled Cheque"),
            "Mass hiring for warehouse operations - picking, packing, and sorting. "+
            "Physical fitness required. Multiple shifts. On-the-spot offer letters.",
            741,203,60,true,false,"Casual",false,100,44,"2026-05-24","Logistics / Warehouse",
            4.0,"on-par",false,"Very simple process - ID check, brief interview, health check. About 45 min total.");

        addSeed(6L,2,"MF","Muthoot Finance","Field Recovery Officer",
            "Thrippunithura, Ernakulam",5.1,"₹12,000 – 16,000 + commission","Full Time",
            list("2026-05-29"),"2026-05-29","10:00 AM – 12:00 PM",
            list("Resume","Aadhar Card","PAN Card","Driving Licence","Two-Wheeler RC Book","10th Certificate"),
            "Gold loan field officers needed. Two-wheeler mandatory. Commission up to Rs.8,000/mo extra.",
            287,31,48,false,false,"Formal",false,15,9,"2026-05-25","Finance / NBFC",
            3.5,"below",false,"Listing not yet verified. Call HR before travelling.");

        addSeed(7L,1,"RD","Reliance Digital","Sales Associate",
            "Lulu Mall, Edappally",2.1,"₹13,000 – 16,000 + incentives","Full Time",
            list("2026-05-28","2026-05-29"),"2026-05-29","12:00 PM – 5:00 PM",
            list("Resume","Aadhar Card","10th Certificate","2 Passport Photos"),
            "Walk-in for electronics retail sales at Lulu Mall. Weekend working mandatory. "+
            "Product training provided. Rotational morning/evening shifts.",
            445,58,64,true,false,"Smart Casual",true,25,17,"2026-05-26","Retail / Sales",
            3.8,"on-par",false,"Know 3 popular smartphones and specs. Pitch benefits, not features.");

        addSeed(8L,2,"KM","KIMS Health","Medical Receptionist",
            "Kundannoor, Ernakulam",3.8,"₹14,000 – 18,000 / mo","Full Time",
            list("2026-05-29","2026-05-30"),"2026-05-30","9:00 AM – 12:00 PM",
            list("Resume","Aadhar Card","PAN Card","Degree/Diploma Certificate","2 Passport Photos"),
            "Openings for Medical Receptionists at KIMS Health. Hospital experience preferred. "+
            "Fluency in Malayalam + English mandatory.",
            364,41,53,true,false,"Formal",false,12,5,"2026-05-26","Healthcare",
            4.3,"on-par",false,"Emphasise patient-facing experience and composure under pressure.");

        addSeed(9L,1,"TC","TCS BPS","Data Entry Operator",
            "Infopark Campus, Kakkanad",1.5,"₹15,500 – 18,500 / mo","Full Time",
            list("2026-05-31"),"2026-05-31","10:00 AM – 3:00 PM",
            list("Resume","Aadhar Card","PAN Card","All Degree/Diploma Marksheets","Recent Passport Photo"),
            "Bulk hiring for Data Entry Operators. Typing speed 35+ WPM required. "+
            "Contract role with high conversion chance. Day and night shifts available.",
            531,78,79,true,false,"Smart Casual",false,60,28,"2026-05-26","IT / Operations",
            4.2,"on-par",false,"TCS BPS: typing test first then HR. Clear typing (35 WPM) = HR is easy.");

        addSeed(10L,3,"FP","Flipkart Logistics","Delivery Executive",
            "Edapally Junction",2.9,"₹16,000 – 22,000 / mo","Full Time",
            list("2026-05-28","2026-05-29","2026-05-30"),"2026-05-30","9:00 AM – 1:00 PM",
            list("Aadhar Card","Driving Licence (LMV mandatory)","Two-Wheeler RC Book",
                 "PAN Card","Bank Account Details","2 Passport Photos"),
            "Mass recruitment for last-mile delivery executives. Fixed salary + Rs.8-12 per delivery incentive. "+
            "Own two-wheeler mandatory. Kochi city knowledge preferred.",
            688,119,58,true,false,"Casual",false,80,35,"2026-05-25","Logistics / Warehouse",
            3.6,"above",false,"Ask about avg deliveries per day. Negotiate your delivery zone.");

        // EXPIRED listings (auto-purged from user feed)
        addSeed(11L,1,"KT","Kerala Tourism","Tour Guide",
            "Fort Kochi",8.2,"₹10,000 – 14,000 / mo","Seasonal",
            list("2026-05-24","2026-05-25"),"2026-05-25","9:00 AM – 1:00 PM",
            list("Resume","Aadhar Card","Language Proficiency Certificates"),
            "Walk-in for seasonal tour guides at Fort Kochi heritage site.",
            120,28,40,true,true,"Uniform Provided",false,10,0,"2026-05-23","Tourism / Hospitality",
            4.0,"below",false,"");

        addSeed(12L,2,"BP","Byju's","Academic Counsellor",
            "Kaloor, Ernakulam",3.2,"₹12,000 + commission","Full Time",
            list("2026-05-22","2026-05-23"),"2026-05-23","11:00 AM – 4:00 PM",
            list("Resume","Aadhar Card","Degree Certificate"),
            "Academic counselling and EdTech product sales. Target-based commission.",
            89,12,35,false,true,"Smart Casual",false,20,0,"2026-05-21","Education / Training",
            2.9,"below",false,"");
    }

    private static List<String> list(String... vals) {
        return new ArrayList<>(Arrays.asList(vals));
    }

    private void addSeed(Long id, int zoneId, String abbr, String company, String role,
            String location, double distance, String salary, String type,
            List<String> dates, String lastDate, String time, List<String> docs,
            String description, int hotScore, int goingCount, int matchPercent,
            boolean verified, boolean expired, String dresscode, boolean fcfs,
            int seats, int seatsLeft, String postedDate, String category,
            double companyRating, String salaryBenchmark, boolean urgent, String tip) {
        Job j = new Job();
        j.id = id; j.zoneId = zoneId; j.abbr = abbr; j.company = company; j.role = role;
        j.location = location; j.distance = distance; j.salary = salary; j.type = type;
        j.dates = dates; j.lastDate = lastDate; j.time = time; j.docs = docs;
        j.description = description; j.hotScore = hotScore; j.goingCount = goingCount;
        j.matchPercent = matchPercent; j.verified = verified; j.expired = expired;
        j.dresscode = dresscode; j.fcfs = fcfs; j.seats = seats; j.seatsLeft = seatsLeft;
        j.postedDate = postedDate; j.category = category; j.companyRating = companyRating;
        j.salaryBenchmark = salaryBenchmark; j.urgent = urgent; j.interviewTip = tip;
        jobs.add(j);
    }

    // ─── Finders ─────────────────────────────────────────────────
    public Optional<User> findByEmail(String email) {
        return users.stream().filter(u -> u.email.equalsIgnoreCase(email)).findFirst();
    }
    public Optional<User> findById(Long id) {
        return users.stream().filter(u -> u.id.equals(id)).findFirst();
    }
    public Optional<Job> findJob(Long id) {
        return jobs.stream().filter(j -> j.id.equals(id)).findFirst();
    }
    public List<Job> active() {
        return jobs.stream().filter(j -> !j.expired).collect(Collectors.toList());
    }

    // ─── Mutations ───────────────────────────────────────────────
    public void addUser(User u)  { u.id = userSeq.incrementAndGet(); users.add(u); }
    public Long nextJobId()      { return jobSeq.incrementAndGet(); }
    public void removeJob(Long id) { jobs.removeIf(j -> j.id.equals(id)); }

    // ─── Saved / Going ────────────────────────────────────────────
    public Set<Long> getSaved(Long uid) {
        return savedMap.computeIfAbsent(uid, k -> ConcurrentHashMap.newKeySet());
    }
    public Set<Long> getGoing(Long uid) {
        return goingMap.computeIfAbsent(uid, k -> ConcurrentHashMap.newKeySet());
    }
    public boolean toggleSaved(Long uid, Long jobId) {
        Set<Long> s = getSaved(uid);
        if (s.contains(jobId)) { s.remove(jobId); return false; }
        s.add(jobId); return true;
    }
    public boolean toggleGoing(Long uid, Long jobId) {
        Set<Long> g = getGoing(uid);
        boolean added;
        if (g.contains(jobId)) { g.remove(jobId); added = false; }
        else { g.add(jobId); added = true; }
        findJob(jobId).ifPresent(j -> j.goingCount += (added ? 1 : -1));
        return added;
    }

    // ─── Admin Stats ──────────────────────────────────────────────
    public String statsJson() {
        long expiredCount = jobs.stream().filter(j -> j.expired).count();
        long userCount    = users.stream().filter(u -> "USER".equals(u.role)).count();
        long activeZones  = zones.stream().filter(z -> z.active).count();
        long totalGoing   = goingMap.values().stream().mapToLong(Set::size).sum();
        long totalSaved   = savedMap.values().stream().mapToLong(Set::size).sum();
        return "{" +
            "\"totalJobs\":"   + jobs.size()   +
            ",\"activeJobs\":" + active().size()+
            ",\"expiredJobs\":" + expiredCount  +
            ",\"totalUsers\":" + userCount      +
            ",\"totalZones\":" + zones.size()   +
            ",\"activeZones\":" + activeZones   +
            ",\"totalGoing\":" + totalGoing     +
            ",\"totalSaved\":" + totalSaved     +
        "}";
    }
}
