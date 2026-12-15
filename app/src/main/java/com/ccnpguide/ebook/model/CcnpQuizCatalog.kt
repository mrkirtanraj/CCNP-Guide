package com.ccnpguide.ebook.model

object CcnpQuizCatalog {
    const val MOCK_EXAM_CHAPTER_ID = "all_routing"
    const val MOCK_EXAM_QUESTION_COUNT = 10

    val routingQuestions: List<QuizQuestion> = listOf(
        // ==================== Ch 01: WAN Encapsulation: PPP and PPPoE ====================
        QuizQuestion(
            id = "q_r01_1",
            chapterId = "r_ch01",
            question = "Which PPP sub-protocol is responsible for negotiating link-layer options such as authentication method, compression, and MRU before Layer 3 protocols are initialized?",
            options = listOf(
                "Network Control Protocol (NCP)",
                "Link Control Protocol (LCP)",
                "IP Control Protocol (IPCP)",
                "Challenge Handshake Authentication Protocol (CHAP)"
            ),
            correctOptionIndex = 1,
            explanation = "PPP uses LCP (Link Control Protocol) to establish, configure, and test the data-link connection and authentication before NCP brings up Layer 3 protocols like IPCP.",
            pdfPageIndex = 9
        ),
        QuizQuestion(
            id = "q_r01_2",
            chapterId = "r_ch01",
            question = "Why is CHAP preferred over PAP for PPP authentication on production WAN links?",
            options = listOf(
                "CHAP encrypts all user data payloads across the serial link",
                "CHAP uses a 3-way MD5 challenge hash and never sends the password in cleartext",
                "PAP only works over Ethernet PPPoE interfaces",
                "CHAP automatically configures Multilink PPP load balancing"
            ),
            correctOptionIndex = 1,
            explanation = "PAP transmits usernames and passwords in cleartext during a 2-way handshake, whereas CHAP sends a periodic 3-way challenge using an MD5 hash.",
            pdfPageIndex = 12
        ),
        QuizQuestion(
            id = "q_r01_3",
            chapterId = "r_ch01",
            question = "When configuring a Cisco IOS PPPoE client Dialer interface, what MTU value should you set to prevent fragmentation from the 8-byte PPPoE + PPP header overhead?",
            options = listOf(
                "1500 bytes",
                "1492 bytes",
                "1460 bytes",
                "1400 bytes"
            ),
            correctOptionIndex = 1,
            explanation = "Standard Ethernet MTU is 1500 bytes. PPPoE adds 6 bytes and the PPP protocol field adds 2 bytes (8 bytes total), leaving 1492 bytes for the IP MTU.",
            pdfPageIndex = 17
        ),
        QuizQuestion(
            id = "q_r01_4",
            chapterId = "r_ch01",
            question = "Which command verifies active PPPoE client sessions and the peer concentrator MAC address on a Cisco router?",
            options = listOf(
                "show ip interface brief",
                "show pppoe session",
                "show dialer maps",
                "show controllers serial 0/0/0"
            ),
            correctOptionIndex = 1,
            explanation = "'show pppoe session' displays the active session ID, local interface, Dialer interface, and remote PPPoE server MAC address.",
            pdfPageIndex = 20
        ),

        // ==================== Ch 02: Layer 3 Switching and CEF ====================
        QuizQuestion(
            id = "q_r02_1",
            chapterId = "r_ch02",
            question = "Which two primary data structures does Cisco Express Forwarding (CEF) maintain in the data plane for wire-speed packet forwarding?",
            options = listOf(
                "Routing Information Base (RIB) and ARP Cache",
                "Forwarding Information Base (FIB) and Adjacency Table",
                "MAC Address Table and Spanning Tree Topology Table",
                "Fast Switching Cache and Process Queue"
            ),
            correctOptionIndex = 1,
            explanation = "CEF pre-populates the FIB (mirrored from the IP routing table) and the Adjacency Table (Layer 2 rewrite headers from ARP/NDP) so packets never wait for process switching.",
            pdfPageIndex = 24
        ),
        QuizQuestion(
            id = "q_r02_2",
            chapterId = "r_ch02",
            question = "In a CEF Adjacency Table, what does a 'glean' adjacency indicate?",
            options = listOf(
                "The destination is reachable only via a static null0 discard route",
                "The router is directly connected to the subnet, but no specific host L2 MAC entry exists yet",
                "CEF is disabled globally and packets are falling back to process switching",
                "The packet requires GRE encapsulation before forwarding"
            ),
            correctOptionIndex = 1,
            explanation = "A glean adjacency tells the router that a prefix is directly attached on an interface, triggering ARP resolution for individual host IPs when traffic arrives.",
            pdfPageIndex = 25
        ),
        QuizQuestion(
            id = "q_r02_3",
            chapterId = "r_ch02",
            question = "Which switching path is the slowest on Cisco IOS because every packet triggers a CPU interrupt and full RIB lookup?",
            options = listOf(
                "Distributed CEF",
                "Fast Switching",
                "Process Switching",
                "Optimum Switching"
            ),
            correctOptionIndex = 2,
            explanation = "Process switching inspects every individual packet on the main CPU via the RIB rather than using a route cache or hardware FIB.",
            pdfPageIndex = 22
        ),

        // ==================== Ch 03: IP Routing Fundamentals & Static Routing ====================
        QuizQuestion(
            id = "q_r03_1",
            chapterId = "r_ch03",
            question = "A router has routes to 10.10.0.0/16 via EIGRP (AD 90), 10.10.4.0/24 via OSPF (AD 110), and 10.10.4.128/25 via static (AD 1). Which route is selected for packet destination 10.10.4.130?",
            options = listOf(
                "10.10.0.0/16 via EIGRP because EIGRP has a lower AD than OSPF",
                "10.10.4.0/24 via OSPF because it matches a Class C boundary",
                "10.10.4.128/25 via static because longest prefix match always wins first",
                "The default route 0.0.0.0/0 if configured"
            ),
            correctOptionIndex = 2,
            explanation = "Routers always select the most specific matching prefix (longest subnet mask) first. Administrative Distance is only compared when two sources advertise the exact same prefix and mask.",
            pdfPageIndex = 28
        ),
        QuizQuestion(
            id = "q_r03_2",
            chapterId = "r_ch03",
            question = "How do you configure a floating static backup route that only enters the routing table if the primary OSPF route (AD 110) disappears?",
            options = listOf(
                "Set the static route metric lower than OSPF's cost",
                "Configure the static route with an Administrative Distance higher than 110 (e.g., 120)",
                "Attach a route-map setting local-preference 50",
                "Use the 'permanent' keyword at the end of the ip route command"
            ),
            correctOptionIndex = 1,
            explanation = "Default static route AD is 1. Raising its AD above OSPF's 110 (e.g., 'ip route 192.168.1.0 255.255.255.0 10.0.0.2 120') keeps it out of the RIB until the OSPF path fails.",
            pdfPageIndex = 31
        ),
        QuizQuestion(
            id = "q_r03_3",
            chapterId = "r_ch03",
            question = "Why pair a static default route with IP SLA and object tracking ('track 1 ip sla 1 reachability')?",
            options = listOf(
                "To encrypt the static route advertisement across BGP",
                "To automatically withdraw the static route if the remote gateway becomes unreachable even while the local interface stays up",
                "To bypass Cisco Express Forwarding for ICMP probes",
                "To lower the Administrative Distance from 1 to 0"
            ),
            correctOptionIndex = 1,
            explanation = "A next-hop static route remains in the RIB as long as the egress interface is up/up. IP SLA tracking detects upstream blackholes and removes the static route automatically.",
            pdfPageIndex = 34
        ),

        // ==================== Ch 04: EIGRP ====================
        QuizQuestion(
            id = "q_r04_1",
            chapterId = "r_ch04",
            question = "Which condition must a non-successor EIGRP path satisfy to qualify as a loop-free Feasible Successor?",
            options = listOf(
                "Reported Distance (RD) must be strictly less than the Successor's Feasible Distance (FD)",
                "Feasible Distance (FD) must equal the router's own Advertised Distance",
                "Reported Distance (RD) must be less than or equal to the router's current RD",
                "The neighbor must belong to a different Autonomous System"
            ),
            correctOptionIndex = 0,
            explanation = "The EIGRP Feasibility Condition requires RD < FD (of the best/successor path). This guarantees the backup path cannot loop back through the current router.",
            pdfPageIndex = 42
        ),
        QuizQuestion(
            id = "q_r04_2",
            chapterId = "r_ch04",
            question = "By default in Classic EIGRP, which two K-values are enabled (set to 1) in the composite metric formula?",
            options = listOf(
                "K1 (Bandwidth) and K2 (Load)",
                "K1 (Bandwidth) and K3 (Delay)",
                "K3 (Delay) and K5 (MTU)",
                "K2 (Load) and K4 (Reliability)"
            ),
            correctOptionIndex = 1,
            explanation = "By default K1=1, K2=0, K3=1, K4=0, K5=0—meaning EIGRP calculates metric using minimum Bandwidth along the path and cumulative Delay.",
            pdfPageIndex = 47
        ),
        QuizQuestion(
            id = "q_r04_3",
            chapterId = "r_ch04",
            question = "What is a key operational benefit of configuring remote spoke routers with 'eigrp stub'?",
            options = listOf(
                "It turns the spoke into a BGP Route Reflector",
                "It prevents hub routers from sending DUAL Query messages to the spoke during route convergence, avoiding Stuck-in-Active (SIA)",
                "It doubles the EIGRP hold timer to 180 seconds",
                "It disables authentication across all EIGRP interfaces"
            ),
            correctOptionIndex = 1,
            explanation = "Stub routers advertise themselves as non-transit, so upstream neighbors do not query them when routes go active—dramatically limiting query scope and preventing SIA timeouts.",
            pdfPageIndex = 56
        ),
        QuizQuestion(
            id = "q_r04_4",
            chapterId = "r_ch04",
            question = "Which EIGRP Named Mode feature resolves metric saturation on 10Gbps+ links?",
            options = listOf(
                "64-bit Wide Metrics",
                "Split-Horizon suppression",
                "Passive-interface default",
                "Auto-summary enabled by default"
            ),
            correctOptionIndex = 0,
            explanation = "Classic 32-bit EIGRP metrics cannot differentiate 10G vs 100G interfaces accurately. EIGRP Named Mode uses 64-bit Wide Metrics (rib-scale 128).",
            pdfPageIndex = 51
        ),

        // ==================== Ch 05: OSPF ====================
        QuizQuestion(
            id = "q_r05_1",
            chapterId = "r_ch05",
            question = "During OSPF adjacency formation, if two routers remain stuck in the EXSTART state, what is the most common cause?",
            options = listOf(
                "Area number mismatch between neighbors",
                "IP MTU mismatch between the two connected interfaces",
                "Duplicate OSPF process IDs",
                "Missing default-information originate"
            ),
            correctOptionIndex = 1,
            explanation = "Routers exchange Database Description (DBD) packets containing interface MTU in EXSTART. If MTUs differ and 'ip ospf mtu-ignore' is not set, adjacency stalls in EXSTART/EXCHANGE.",
            pdfPageIndex = 64
        ),
        QuizQuestion(
            id = "q_r05_2",
            chapterId = "r_ch05",
            question = "Which OSPF area type blocks external Type 5 LSAs AND inter-area Type 3/4 LSAs, relying on a single ABR-injected Type 3 default route?",
            options = listOf(
                "Standard Stub Area",
                "Totally Stubby Area (area X stub no-summary)",
                "Not-So-Stubby Area (NSSA)",
                "Backbone Area 0"
            ),
            correctOptionIndex = 1,
            explanation = "A Standard Stub Area blocks Type 4 & 5 LSAs, while a Totally Stubby Area ('no-summary' on the ABR) also blocks Type 3 summary LSAs and replaces them with a default route.",
            pdfPageIndex = 77
        ),
        QuizQuestion(
            id = "q_r05_3",
            chapterId = "r_ch05",
            question = "Which OSPF LSA type is generated by an Autonomous System Boundary Router (ASBR) inside an NSSA before the ABR translates it to Type 5?",
            options = listOf(
                "Type 2 Network LSA",
                "Type 4 ASBR Summary LSA",
                "Type 7 NSSA External LSA",
                "Type 1 Router LSA"
            ),
            correctOptionIndex = 2,
            explanation = "NSSAs prohibit Type 5 LSAs, so an ASBR inside an NSSA originates Type 7 LSAs; the NSSA ABR then translates Type 7 into Type 5 for the rest of the OSPF domain.",
            pdfPageIndex = 78
        ),
        QuizQuestion(
            id = "q_r05_4",
            chapterId = "r_ch05",
            question = "On an OSPF Broadcast multi-access segment, which IPv4 multicast address do DROther routers use to send LSUs to the DR and BDR?",
            options = listOf(
                "224.0.0.5 (AllSPFRouters)",
                "224.0.0.6 (AllDRouters)",
                "224.0.0.10",
                "224.0.0.9"
            ),
            correctOptionIndex = 1,
            explanation = "DROther routers send updates to the DR and BDR using 224.0.0.6, and the DR floods updates back out to all OSPF routers using 224.0.0.5.",
            pdfPageIndex = 68
        ),

        // ==================== Ch 06: BGP ====================
        QuizQuestion(
            id = "q_r06_1",
            chapterId = "r_ch06",
            question = "Why does iBGP normally require a full mesh between all BGP speakers inside an Autonomous System?",
            options = listOf(
                "iBGP uses UDP port 179 which does not support transit forwarding",
                "iBGP split-horizon prevents a router from advertising routes learned from one iBGP peer to another iBGP peer",
                "iBGP removes the AS_PATH attribute on every hop",
                "iBGP has a lower Administrative Distance than eBGP"
            ),
            correctOptionIndex = 1,
            explanation = "Because AS_PATH is not modified within the same AS, iBGP enforces a split-horizon rule forbidding re-advertisement between iBGP peers unless Route Reflectors or Confederations are used.",
            pdfPageIndex = 86
        ),
        QuizQuestion(
            id = "q_r06_2",
            chapterId = "r_ch06",
            question = "Which BGP attribute is Cisco-proprietary, local to the router only, and checked FIRST in the BGP best-path selection algorithm?",
            options = listOf(
                "LOCAL_PREF",
                "MED (Multi-Exit Discriminator)",
                "WEIGHT",
                "ORIGIN"
            ),
            correctOptionIndex = 2,
            explanation = "Weight is checked before Local Preference, AS_PATH, and MED. It is never advertised to BGP peers and applies strictly to the local router.",
            pdfPageIndex = 93
        ),
        QuizQuestion(
            id = "q_r06_3",
            chapterId = "r_ch06",
            question = "When an edge router learns an eBGP prefix and forwards it to internal iBGP peers, why is 'neighbor <ip> next-hop-self' commonly configured?",
            options = listOf(
                "iBGP keeps the external eBGP peer's IP as NEXT_HOP by default, which internal routers may not have a route to reach",
                "To override the BGP Router ID",
                "To strip private AS numbers from the update",
                "To enable BGP graceful restart"
            ),
            correctOptionIndex = 0,
            explanation = "Unlike eBGP, iBGP does not change the NEXT_HOP attribute automatically. Configuring 'next-hop-self' rewrites NEXT_HOP to the border router's reachable loopback IP.",
            pdfPageIndex = 88
        ),
        QuizQuestion(
            id = "q_r06_4",
            chapterId = "r_ch06",
            question = "Which BGP attribute is used to influence inbound traffic from a neighboring AS by suggesting the preferred entry point into your AS?",
            options = listOf(
                "Weight",
                "Local Preference",
                "MED (Multi-Exit Discriminator)",
                "Next-Hop"
            ),
            correctOptionIndex = 2,
            explanation = "Lower MED is preferred when comparing multiple paths from the same neighboring AS, making it the standard attribute (along with AS-Path prepending) to guide inbound traffic.",
            pdfPageIndex = 95
        ),

        // ==================== Ch 07: IPv6 Addressing & Routing ====================
        QuizQuestion(
            id = "q_r07_1",
            chapterId = "r_ch07",
            question = "Which protocol replaces IPv4 ARP in IPv6 for resolving Layer 2 MAC addresses and performing Duplicate Address Detection (DAD)?",
            options = listOf(
                "IGMPv3",
                "Neighbor Discovery Protocol (NDP) using ICMPv6",
                "DHCPv6 Prefix Delegation",
                "Reverse ARP (RARP)"
            ),
            correctOptionIndex = 1,
            explanation = "IPv6 eliminates broadcast ARP and relies on ICMPv6 Neighbor Solicitation / Neighbor Advertisement messages within NDP.",
            pdfPageIndex = 102
        ),
        QuizQuestion(
            id = "q_r07_2",
            chapterId = "r_ch07",
            question = "What next-hop address type do OSPFv3 and EIGRPv6 automatically use when advertising routes across a link?",
            options = listOf(
                "Global Unicast Address (2000::/3)",
                "Unique Local Address (FC00::/7)",
                "Link-Local Address (FE80::/10)",
                "Anycast Loopback Address"
            ),
            correctOptionIndex = 2,
            explanation = "IPv6 IGPs (OSPFv3, EIGRPv6, RIPng) form adjacencies and set route next-hops using the neighbor's FE80:: link-local address.",
            pdfPageIndex = 105
        ),
        QuizQuestion(
            id = "q_r07_3",
            chapterId = "r_ch07",
            question = "How does MP-BGP support IPv6 prefixes inside a router bgp process?",
            options = listOf(
                "By running a completely separate BGP process ID for IPv6",
                "By enabling 'address-family ipv6 unicast' and activating neighbors under that address family",
                "By tunneling all IPv6 prefixes inside GRE automatically",
                "By converting IPv6 prefixes to 32-bit IPv4 routes"
            ),
            correctOptionIndex = 1,
            explanation = "MP-BGP uses 'address-family ipv6 unicast' (with 'neighbor <ip> activate') to carry IPv6 NLRI over either IPv4 or IPv6 peering sessions.",
            pdfPageIndex = 108
        ),

        // ==================== Ch 08: GRE Tunnels & IPv6 Transition ====================
        QuizQuestion(
            id = "q_r08_1",
            chapterId = "r_ch08",
            question = "What causes the '%TUN-5-RECURDOWN: Tunnel0 temporarily disabled due to recursive routing' error on a GRE tunnel?",
            options = listOf(
                "The tunnel interface MTU exceeds 1500 bytes",
                "The router learns a better route to the tunnel destination IP through the Tunnel interface itself",
                "GRE keepalives are enabled on only one side of the tunnel",
                "IPv6 unicast-routing is disabled globally"
            ),
            correctOptionIndex = 1,
            explanation = "If the dynamic IGP running over Tunnel0 advertises the tunnel endpoint's underlay IP, the router tries to reach the tunnel destination via Tunnel0 itself, triggering a recursive loop.",
            pdfPageIndex = 113
        ),
        QuizQuestion(
            id = "q_r08_2",
            chapterId = "r_ch08",
            question = "How many bytes of overhead does a standard GRE + outer IPv4 header add to an encapsulated packet?",
            options = listOf(
                "8 bytes",
                "24 bytes (20-byte outer IPv4 + 4-byte GRE)",
                "56 bytes",
                "64 bytes"
            ),
            correctOptionIndex = 1,
            explanation = "GRE encapsulation adds 24 bytes (20-byte IPv4 + 4-byte GRE header), which is why Cisco IOS defaults Tunnel MTU to 1476 bytes (1500 - 24).",
            pdfPageIndex = 111
        ),
        QuizQuestion(
            id = "q_r08_3",
            chapterId = "r_ch08",
            question = "Which command helps prevent oversized TCP segments from fragmenting inside a GRE tunnel?",
            options = listOf(
                "ip tcp adjust-mss 1436",
                "tunnel mode ipv6ip 6to4",
                "ip cef accounting",
                "no ip redirects"
            ),
            correctOptionIndex = 0,
            explanation = "Lowering TCP MSS (e.g., 1436 bytes = 1476 GRE MTU - 40 bytes IP/TCP headers) avoids mid-path fragmentation and improves throughput.",
            pdfPageIndex = 112
        ),

        // ==================== Ch 09: DMVPN, IPsec VPN & MPLS ====================
        QuizQuestion(
            id = "q_r09_1",
            chapterId = "r_ch09",
            question = "In DMVPN Phase 3, which two commands enable dynamic direct spoke-to-spoke tunnels without forcing traffic to transit the Hub?",
            options = listOf(
                "ip nhrp redirect on the Hub and ip nhrp shortcut on Spokes",
                "tunnel mode gre ip on both Hub and Spokes",
                "no ip split-horizon on Spokes only",
                "ip nhrp map multicast dynamic on Spokes"
            ),
            correctOptionIndex = 0,
            explanation = "DMVPN Phase 3 uses 'ip nhrp redirect' on the Hub and 'ip nhrp shortcut' on Spokes so spokes resolve each other's NBMA addresses directly while allowing Hub summarization.",
            pdfPageIndex = 115
        ),
        QuizQuestion(
            id = "q_r09_2",
            chapterId = "r_ch09",
            question = "Which Cisco IOS feature virtualizes the routing and forwarding tables on a single physical router without requiring MPLS labels in the core?",
            options = listOf(
                "VRF-Lite",
                "LDP (Label Distribution Protocol)",
                "NHRP Registration",
                "DMVPN Phase 1"
            ),
            correctOptionIndex = 0,
            explanation = "VRF-Lite separates customer or tenant routing instances (RIB/CEF) per interface or subinterface directly on enterprise routers without MPLS.",
            pdfPageIndex = 119
        ),
        QuizQuestion(
            id = "q_r09_3",
            chapterId = "r_ch09",
            question = "In an MPLS network, which router role pushes (imposes) the initial label onto an incoming unlabeled IP packet?",
            options = listOf(
                "P (Provider) core router",
                "Ingress PE (Provider Edge) LER",
                "Route Reflector",
                "Customer Edge (CE) router"
            ),
            correctOptionIndex = 1,
            explanation = "The Ingress PE (Label Edge Router) performs an IP lookup and pushes the MPLS label; P routers swap labels, and the Egress PE (or penultimate hop via PHP) pops the label.",
            pdfPageIndex = 120
        ),

        // ==================== Ch 10: Device Management: AAA, Syslog & SNMP ====================
        QuizQuestion(
            id = "q_r10_1",
            chapterId = "r_ch10",
            question = "What is a major difference between TACACS+ and RADIUS for Cisco device administration?",
            options = listOf(
                "TACACS+ uses TCP port 49 and encrypts the entire packet body; RADIUS uses UDP and encrypts only the password",
                "RADIUS supports per-command authorization while TACACS+ does not",
                "TACACS+ combines Authentication and Authorization into a single step",
                "RADIUS uses TCP port 22 exclusively"
            ),
            correctOptionIndex = 0,
            explanation = "TACACS+ separates Authentication, Authorization, and Accounting over TCP/49 and encrypts the full payload, making it ideal for router/switch CLI administration.",
            pdfPageIndex = 123
        ),
        QuizQuestion(
            id = "q_r10_2",
            chapterId = "r_ch10",
            question = "In Syslog severity levels (0 to 7), which level number represents the most critical condition ('Emergency')?",
            options = listOf(
                "Level 7",
                "Level 5",
                "Level 1",
                "Level 0"
            ),
            correctOptionIndex = 3,
            explanation = "Syslog severities run from 0 (Emergencies) down in urgency to 7 (Debugging). Setting 'logging trap warnings' (level 4) captures levels 0 through 4.",
            pdfPageIndex = 126
        ),
        QuizQuestion(
            id = "q_r10_3",
            chapterId = "r_ch10",
            question = "Which SNMPv3 security level provides both packet integrity authentication and payload encryption?",
            options = listOf(
                "noAuthNoPriv",
                "authNoPriv",
                "authPriv",
                "v2c-community"
            ),
            correctOptionIndex = 2,
            explanation = "SNMPv3 'authPriv' authenticates messages (SHA/MD5) and encrypts SNMP payloads (AES/DES) for secure network monitoring.",
            pdfPageIndex = 127
        )
    )

    fun questionsForChapter(chapterId: String): List<QuizQuestion> {
        return if (chapterId == MOCK_EXAM_CHAPTER_ID) {
            // Deterministic representative mix across all 10 routing chapters (1 per chapter)
            CcnpCatalog.chaptersForBook(BookId.ROUTING).mapNotNull { ch ->
                routingQuestions.firstOrNull { it.chapterId == ch.id }
            }.take(MOCK_EXAM_QUESTION_COUNT)
        } else {
            routingQuestions.filter { it.chapterId == chapterId }
        }
    }

    fun isQuizFreePreview(chapterId: String): Boolean {
        if (chapterId == MOCK_EXAM_CHAPTER_ID) return false
        return CcnpCatalog.chapters.firstOrNull { it.id == chapterId }?.isFreePreview == true
    }
}
