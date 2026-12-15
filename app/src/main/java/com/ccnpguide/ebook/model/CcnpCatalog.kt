package com.ccnpguide.ebook.model

object CcnpCatalog {
    const val TOTAL_PDF_PAGES = 247
    const val BOOK_1_COVER_PAGE = 0
    const val BOOK_1_CONTENTS_PAGE = 3
    const val BOOK_2_COVER_PAGE = 129
    const val BOOK_2_CONTENTS_PAGE = 131

    // Free preview ranges (0-based PDF page indices):
    // Book 1 front matter (0..6) + Book 1 Ch 1 (7..21)
    // Book 2 front matter (129..134) + Book 2 Ch 1 (135..142)
    val freePreviewPages: Set<Int> = buildSet {
        addAll(0..21)
        addAll(129..142)
    }

    val chapters: List<CcnpChapter> = listOf(
        // ==================== BOOK 1: CCNP ROUTING ====================
        CcnpChapter(
            id = "r_ch01",
            bookId = BookId.ROUTING,
            number = 1,
            title = "WAN Encapsulation: PPP and PPPoE",
            summary = "LCP/NCP negotiation, PAP vs CHAP authentication, Multilink PPP, and PPPoE client/server config.",
            startPdfPage = 7,
            endPdfPage = 21,
            isFreePreview = true,
            sections = listOf(
                CcnpSection("1.1 WAN Encapsulation Fundamentals", 7),
                CcnpSection("1.2 PPP Architecture: LCP and NCP", 9),
                CcnpSection("1.3 PPP Authentication: PAP and CHAP", 12),
                CcnpSection("1.4 Multilink PPP and Compression", 15),
                CcnpSection("1.5 PPPoE Client and Server Setup", 17),
                CcnpSection("1.6 Troubleshooting PPP and PPPoE", 20)
            )
        ),
        CcnpChapter(
            id = "r_ch02",
            bookId = BookId.ROUTING,
            number = 2,
            title = "Layer 3 Switching and CEF",
            summary = "Process vs Fast vs Cisco Express Forwarding, FIB & Adjacency tables, and hardware switching verification.",
            startPdfPage = 22,
            endPdfPage = 27,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("2.1 Switching Paths Overview", 22),
                CcnpSection("2.2 Cisco Express Forwarding (CEF)", 24),
                CcnpSection("2.3 FIB & Adjacency Table Verification", 26)
            )
        ),
        CcnpChapter(
            id = "r_ch03",
            bookId = BookId.ROUTING,
            number = 3,
            title = "IP Routing Fundamentals and Static Routing",
            summary = "Longest prefix match, administrative distance, recursive lookups, floating static routes, and IP SLA tracking.",
            startPdfPage = 28,
            endPdfPage = 37,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("3.1 Routing Table & Longest Prefix Match", 28),
                CcnpSection("3.2 Static, Default & Floating Static Routes", 31),
                CcnpSection("3.3 IP SLA & Object Tracking", 34)
            )
        ),
        CcnpChapter(
            id = "r_ch04",
            bookId = BookId.ROUTING,
            number = 4,
            title = "EIGRP — Enhanced Interior Gateway Routing Protocol",
            summary = "DUAL algorithm, Feasible Condition, composite metric, Named Mode, stub routing, filtering, and SIA.",
            startPdfPage = 38,
            endPdfPage = 63,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("4.1 EIGRP Neighborship & Packet Types", 38),
                CcnpSection("4.2 DUAL, FD, RD & Feasible Successors", 42),
                CcnpSection("4.3 Metric Calculation & Variance", 47),
                CcnpSection("4.4 Classic vs EIGRP Named Mode", 51),
                CcnpSection("4.5 Summarization, Stub & Route Filtering", 56),
                CcnpSection("4.6 Stuck-in-Active & Troubleshooting", 61)
            )
        ),
        CcnpChapter(
            id = "r_ch05",
            bookId = BookId.ROUTING,
            number = 5,
            title = "OSPF — Open Shortest Path First",
            summary = "Neighbor states, network types, DR/BDR election, LSA types 1-7, stub/totally stub/NSSA areas, and virtual links.",
            startPdfPage = 64,
            endPdfPage = 85,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("5.1 OSPF Neighbor States & Timers", 64),
                CcnpSection("5.2 Network Types & DR/BDR Election", 68),
                CcnpSection("5.3 OSPF Area Types & LSA Types 1-7", 72),
                CcnpSection("5.4 Stub, Totally Stubby & NSSA", 77),
                CcnpSection("5.5 Summarization, Virtual Links & Auth", 81)
            )
        ),
        CcnpChapter(
            id = "r_ch06",
            bookId = BookId.ROUTING,
            number = 6,
            title = "BGP — Border Gateway Protocol",
            summary = "eBGP vs iBGP rules, Next-Hop-Self, Route Reflectors, 13-step path selection, communities, and filtering.",
            startPdfPage = 86,
            endPdfPage = 101,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("6.1 eBGP, iBGP & Split-Horizon Rules", 86),
                CcnpSection("6.2 Peer Groups & Route Reflectors", 90),
                CcnpSection("6.3 BGP Path Attributes & Best-Path", 93),
                CcnpSection("6.4 Route Maps, Prefix Lists & AS-Path", 98)
            )
        ),
        CcnpChapter(
            id = "r_ch07",
            bookId = BookId.ROUTING,
            number = 7,
            title = "IPv6 Addressing and Routing",
            summary = "EUI-64, NDP, SLAAC, DHCPv6, EIGRPv6, OSPFv3 address families, and MP-BGP for IPv6.",
            startPdfPage = 102,
            endPdfPage = 109,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("7.1 IPv6 Address Types & NDP", 102),
                CcnpSection("7.2 OSPFv3 & EIGRP for IPv6", 105),
                CcnpSection("7.3 MP-BGP IPv6 Address Family", 108)
            )
        ),
        CcnpChapter(
            id = "r_ch08",
            bookId = BookId.ROUTING,
            number = 8,
            title = "GRE Tunnels and IPv6 Transition",
            summary = "Point-to-point GRE encapsulation, recursive routing pitfalls, MTU/MSS tuning, and 6to4/ISATAP.",
            startPdfPage = 110,
            endPdfPage = 114,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("8.1 GRE Tunnel Configuration & Keepalives", 110),
                CcnpSection("8.2 Recursive Routing & IPv6 Tunnels", 113)
            )
        ),
        CcnpChapter(
            id = "r_ch09",
            bookId = BookId.ROUTING,
            number = 9,
            title = "DMVPN, IPsec VPN and MPLS",
            summary = "mGRE & NHRP Phases 1-3, IKEv1/IKEv2 IPsec crypto profiles, VRF-Lite, and MPLS LDP/L3VPN concepts.",
            startPdfPage = 115,
            endPdfPage = 122,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("9.1 DMVPN Phases & NHRP Operation", 115),
                CcnpSection("9.2 IPsec Encryption & VRF-Lite", 118),
                CcnpSection("9.3 MPLS Label Switching Overview", 120)
            )
        ),
        CcnpChapter(
            id = "r_ch10",
            bookId = BookId.ROUTING,
            number = 10,
            title = "Device Management: AAA, Syslog and SNMP",
            summary = "TACACS+ vs RADIUS, role-based CLI, Syslog severity levels, NTP authentication, and SNMPv3.",
            startPdfPage = 123,
            endPdfPage = 128,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("10.1 AAA with TACACS+ and RADIUS", 123),
                CcnpSection("10.2 Syslog, NTP & SNMPv3 Hardening", 126)
            )
        ),

        // ==================== BOOK 2: CCNP SWITCHING ====================
        CcnpChapter(
            id = "s_ch01",
            bookId = BookId.SWITCHING,
            number = 1,
            title = "Switching Fundamentals and Campus Design",
            summary = "Three-tier vs collapsed core campus architecture, CAM/MAC learning, and store-and-forward switching.",
            startPdfPage = 135,
            endPdfPage = 142,
            isFreePreview = true,
            sections = listOf(
                CcnpSection("1.1 Hierarchical Campus Design", 135),
                CcnpSection("1.2 MAC Address Table & Frame Forwarding", 138),
                CcnpSection("1.3 Switch Sizing & TCAM Tables", 141)
            )
        ),
        CcnpChapter(
            id = "s_ch02",
            bookId = BookId.SWITCHING,
            number = 2,
            title = "Neighbour Discovery: CDP and LLDP",
            summary = "Layer 2 discovery timers, security disabling on untrusted edge ports, and LLDP-MED for VoIP.",
            startPdfPage = 143,
            endPdfPage = 146,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("2.1 Cisco Discovery Protocol (CDP)", 143),
                CcnpSection("2.2 LLDP and LLDP-MED Configuration", 145)
            )
        ),
        CcnpChapter(
            id = "s_ch03",
            bookId = BookId.SWITCHING,
            number = 3,
            title = "VLANs, Trunking and VTP",
            summary = "802.1Q tagging, native VLAN mismatch, DTP modes, VTP v1/v2/v3, and VTP pruning.",
            startPdfPage = 147,
            endPdfPage = 157,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("3.1 Static & Dynamic VLAN Assignment", 147),
                CcnpSection("3.2 802.1Q Trunking & DTP Negotiation", 150),
                CcnpSection("3.3 VTP Versions 1, 2 & 3 Operations", 154)
            )
        ),
        CcnpChapter(
            id = "s_ch04",
            bookId = BookId.SWITCHING,
            number = 4,
            title = "Spanning Tree Protocol (802.1D)",
            summary = "Bridge ID, Root Bridge election, Root/Designated/Blocked port selection, timers, and TCN BPDUs.",
            startPdfPage = 158,
            endPdfPage = 170,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("4.1 STP Loop Prevention & Bridge ID", 158),
                CcnpSection("4.2 Root, Designated & Blocked Roles", 162),
                CcnpSection("4.3 STP Port States & Convergence Timers", 167)
            )
        ),
        CcnpChapter(
            id = "s_ch05",
            bookId = BookId.SWITCHING,
            number = 5,
            title = "PVST+, Root Bridge Placement and Path Tuning",
            summary = "Per-VLAN root primary/secondary macros, port cost tuning, and port-priority tie-breaking.",
            startPdfPage = 171,
            endPdfPage = 176,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("5.1 PVST+ Root Primary & Secondary", 171),
                CcnpSection("5.2 Tuning Cost & Port Priority", 174)
            )
        ),
        CcnpChapter(
            id = "s_ch06",
            bookId = BookId.SWITCHING,
            number = 6,
            title = "Spanning Tree Protection",
            summary = "PortFast, BPDU Guard, BPDU Filter, Root Guard, Loop Guard, and UDLD aggressive mode.",
            startPdfPage = 177,
            endPdfPage = 183,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("6.1 PortFast, BPDU Guard & Filter", 177),
                CcnpSection("6.2 Root Guard, Loop Guard & UDLD", 180)
            )
        ),
        CcnpChapter(
            id = "s_ch07",
            bookId = BookId.SWITCHING,
            number = 7,
            title = "Rapid Spanning Tree and Multiple Spanning Tree",
            summary = "RSTP 802.1w sync proposal/agreement, Alternate/Backup ports, and MSTP 802.1s regions & instances.",
            startPdfPage = 184,
            endPdfPage = 191,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("7.1 RSTP (802.1w) Fast Convergence", 184),
                CcnpSection("7.2 MSTP (802.1s) Regions & Instances", 188)
            )
        ),
        CcnpChapter(
            id = "s_ch08",
            bookId = BookId.SWITCHING,
            number = 8,
            title = "EtherChannel",
            summary = "LACP (802.3ad) vs PAgP vs Static On, compatibility checks, load-balancing hashing, and L3 EtherChannel.",
            startPdfPage = 192,
            endPdfPage = 198,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("8.1 PAgP & LACP Negotiation Modes", 192),
                CcnpSection("8.2 Load Balancing & Troubleshooting", 195)
            )
        ),
        CcnpChapter(
            id = "s_ch09",
            bookId = BookId.SWITCHING,
            number = 9,
            title = "Multilayer Switching, Inter-VLAN Routing and DHCP",
            summary = "SVIs vs Routed Ports, router-on-a-stick, DHCP relay (ip helper-address), and DHCPv4 server.",
            startPdfPage = 199,
            endPdfPage = 207,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("9.1 SVI & Routed Port Configuration", 199),
                CcnpSection("9.2 DHCP Server & IP Helper Relay", 204)
            )
        ),
        CcnpChapter(
            id = "s_ch10",
            bookId = BookId.SWITCHING,
            number = 10,
            title = "First-Hop Redundancy: HSRP, VRRP and GLBP",
            summary = "Virtual MACs, preemption, interface tracking, HSRP v1/v2, VRRP RFC standard, and GLBP AVG/AVF.",
            startPdfPage = 208,
            endPdfPage = 218,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("10.1 HSRP States, Preempt & Tracking", 208),
                CcnpSection("10.2 VRRP & GLBP Load Balancing", 214)
            )
        ),
        CcnpChapter(
            id = "s_ch11",
            bookId = BookId.SWITCHING,
            number = 11,
            title = "Switch High Availability",
            summary = "StackWise, VSS, Supervisor SSO/NSF, and graceful restart mechanisms.",
            startPdfPage = 219,
            endPdfPage = 222,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("11.1 StackWise & VSS Redundancy", 219),
                CcnpSection("11.2 SSO, NSF & Supervisor Failover", 221)
            )
        ),
        CcnpChapter(
            id = "s_ch12",
            bookId = BookId.SWITCHING,
            number = 12,
            title = "Layer 2 Security",
            summary = "Port Security, DHCP Snooping, Dynamic ARP Inspection (DAI), IP Source Guard, Private VLANs, and Storm Control.",
            startPdfPage = 223,
            endPdfPage = 233,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("12.1 Port Security & Sticky MAC", 223),
                CcnpSection("12.2 DHCP Snooping, DAI & IPSG", 226),
                CcnpSection("12.3 Private VLANs & 802.1X", 230)
            )
        ),
        CcnpChapter(
            id = "s_ch13",
            bookId = BookId.SWITCHING,
            number = 13,
            title = "IP Telephony and Wireless Support",
            summary = "Voice VLANs, PoE 802.3af/at budgeting, AutoQoS trust boundaries, and CAPWAP AP trunking.",
            startPdfPage = 234,
            endPdfPage = 238,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("13.1 Voice VLANs & PoE Classes", 234),
                CcnpSection("13.2 QoS Trust & Wireless Switch Ports", 237)
            )
        ),
        CcnpChapter(
            id = "s_ch14",
            bookId = BookId.SWITCHING,
            number = 14,
            title = "Monitoring, Management and Access Control",
            summary = "SPAN, RSPAN, ERSPAN mirroring, VACLs, MAC ACLs, and errdisable recovery automation.",
            startPdfPage = 239,
            endPdfPage = 246,
            isFreePreview = false,
            sections = listOf(
                CcnpSection("14.1 SPAN, RSPAN & ERSPAN Sessions", 239),
                CcnpSection("14.2 VACLs & Errdisable Recovery", 243)
            )
        )
    )

    fun chaptersForBook(bookId: BookId): List<CcnpChapter> =
        chapters.filter { it.bookId == bookId }

    fun chapterForPdfPage(pdfPageIndex: Int): CcnpChapter? =
        chapters.firstOrNull { pdfPageIndex in it.startPdfPage..it.endPdfPage }

    fun bookForPdfPage(pdfPageIndex: Int): BookId =
        if (pdfPageIndex < BOOK_2_COVER_PAGE) BookId.ROUTING else BookId.SWITCHING

    fun isPageFreePreview(pdfPageIndex: Int): Boolean =
        pdfPageIndex in freePreviewPages

    fun canAccessPage(pdfPageIndex: Int, isFullUnlocked: Boolean): Boolean =
        isFullUnlocked || isPageFreePreview(pdfPageIndex)

    val cliReferenceEntries: List<CliCommandEntry> = listOf(
        CliCommandEntry(
            id = "cli_ppp",
            bookId = BookId.ROUTING,
            topic = "WAN / PPP",
            title = "PPP with CHAP Authentication",
            commandSnippet = """
                username R2 password 0 Cisco123
                interface Serial0/0/0
                 encapsulation ppp
                 ppp authentication chap
            """.trimIndent(),
            verifyCommand = "show interfaces s0/0/0 | include Encapsulation|LCP",
            examTip = "CHAP sends a 3-way MD5 challenge hash; both routers must share the same cleartext secret.",
            pdfPageIndex = 12,
            isFreePreview = true
        ),
        CliCommandEntry(
            id = "cli_pppoe",
            bookId = BookId.ROUTING,
            topic = "WAN / PPPoE",
            title = "PPPoE Client Dialer Interface",
            commandSnippet = """
                interface GigabitEthernet0/0
                 pppoe enable group global
                 pppoe-client dial-pool-number 1
                interface Dialer1
                 mtu 1492
                 ip address negotiated
                 encapsulation ppp
                 dialer pool 1
            """.trimIndent(),
            verifyCommand = "show pppoe session",
            examTip = "Reduce MTU to 1492 bytes on Dialer interfaces to account for the 8-byte PPPoE + PPP header.",
            pdfPageIndex = 17,
            isFreePreview = true
        ),
        CliCommandEntry(
            id = "cli_eigrp_named",
            bookId = BookId.ROUTING,
            topic = "EIGRP",
            title = "EIGRP Named Mode (IPv4 + Stub)",
            commandSnippet = """
                router eigrp CCNP_LAB
                 address-family ipv4 unicast autonomous-system 100
                  network 10.0.0.0 0.0.0.255
                  eigrp stub connected summary
                 exit-address-family
            """.trimIndent(),
            verifyCommand = "show eigrp address-family ipv4 neighbors",
            examTip = "Named Mode combines IPv4/IPv6 under one process and scales wide metrics to 64-bit.",
            pdfPageIndex = 51,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_ospf_nssa",
            bookId = BookId.ROUTING,
            topic = "OSPF",
            title = "OSPF Totally Stubby & NSSA",
            commandSnippet = """
                router ospf 1
                 area 10 stub no-summary
                 area 20 nssa default-information-originate
            """.trimIndent(),
            verifyCommand = "show ip ospf database",
            examTip = "Totally Stubby blocks Type 3, 4, and 5 LSAs (ABR injects a Type 3 default route). NSSA converts Type 7 to Type 5 at the ABR.",
            pdfPageIndex = 77,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_bgp_rr",
            bookId = BookId.ROUTING,
            topic = "BGP",
            title = "BGP Route Reflector & Next-Hop-Self",
            commandSnippet = """
                router bgp 65001
                 neighbor 10.1.1.2 remote-as 65001
                 neighbor 10.1.1.2 update-source Loopback0
                 neighbor 10.1.1.2 route-reflector-client
                 neighbor 10.1.1.2 next-hop-self
            """.trimIndent(),
            verifyCommand = "show bgp ipv4 unicast summary",
            examTip = "iBGP split-horizon prevents advertising iBGP-learned routes to another iBGP peer unless using a Route Reflector or Confederation.",
            pdfPageIndex = 90,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_dmvpn",
            bookId = BookId.ROUTING,
            topic = "VPN / DMVPN",
            title = "DMVPN Hub mGRE & NHRP",
            commandSnippet = """
                interface Tunnel0
                 ip address 172.16.0.1 255.255.255.0
                 ip nhrp network-id 100
                 ip nhrp map multicast dynamic
                 tunnel source GigabitEthernet0/0
                 tunnel mode gre multipoint
            """.trimIndent(),
            verifyCommand = "show dmvpn",
            examTip = "Phase 3 adds 'ip nhrp redirect' on the hub and 'ip nhrp shortcut' on spokes for direct spoke-to-spoke tunnels.",
            pdfPageIndex = 115,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_cam",
            bookId = BookId.SWITCHING,
            topic = "Switching Basics",
            title = "MAC Address Table & TCAM Inspection",
            commandSnippet = """
                mac address-table aging-time 300
                mac address-table static 0011.2233.4455 vlan 10 interface Gi0/1
            """.trimIndent(),
            verifyCommand = "show mac address-table dynamic",
            examTip = "Unknown unicast frames flood out all ports in the same VLAN except the ingress port.",
            pdfPageIndex = 138,
            isFreePreview = true
        ),
        CliCommandEntry(
            id = "cli_vlan_trunk",
            bookId = BookId.SWITCHING,
            topic = "VLAN & Trunk",
            title = "802.1Q Hardcoded Trunk & Native VLAN",
            commandSnippet = """
                interface GigabitEthernet0/1
                 switchport trunk encapsulation dot1q
                 switchport mode trunk
                 switchport trunk native vlan 999
                 switchport trunk allowed vlan 10,20,30
                 switchport nonegotiate
            """.trimIndent(),
            verifyCommand = "show interfaces trunk",
            examTip = "Always match the Native VLAN on both sides of a trunk and add 'switchport nonegotiate' to disable DTP.",
            pdfPageIndex = 150,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_stp_guard",
            bookId = BookId.SWITCHING,
            topic = "STP Protection",
            title = "PortFast + BPDU Guard & Root Guard",
            commandSnippet = """
                interface range Gi0/1 - 24
                 switchport mode access
                 spanning-tree portfast
                 spanning-tree bpduguard enable
                interface Gi0/25
                 spanning-tree guard root
            """.trimIndent(),
            verifyCommand = "show spanning-tree summary",
            examTip = "BPDU Guard puts a PortFast port into err-disabled state if a BPDU arrives; Root Guard puts ports into root-inconsistent state.",
            pdfPageIndex = 177,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_rstp_mst",
            bookId = BookId.SWITCHING,
            topic = "RSTP / MSTP",
            title = "Rapid PVST+ & MST Region Setup",
            commandSnippet = """
                spanning-tree mode mst
                spanning-tree mst configuration
                 name CAMPUS_CORE
                 revision 1
                 instance 1 vlan 10, 20
                 instance 2 vlan 30, 40
            """.trimIndent(),
            verifyCommand = "show spanning-tree mst configuration",
            examTip = "All switches in the same MST region must share identical Region Name, Revision Number, and VLAN-to-Instance mapping.",
            pdfPageIndex = 188,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_lacp",
            bookId = BookId.SWITCHING,
            topic = "EtherChannel",
            title = "LACP Active Port-Channel",
            commandSnippet = """
                interface range Gi1/0/1 - 2
                 channel-protocol lacp
                 channel-group 10 mode active
                interface Port-channel10
                 switchport mode trunk
            """.trimIndent(),
            verifyCommand = "show etherchannel summary",
            examTip = "LACP Active + Passive forms a bundle; Passive + Passive will NOT form an EtherChannel.",
            pdfPageIndex = 192,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_hsrp",
            bookId = BookId.SWITCHING,
            topic = "FHRP / HSRP",
            title = "HSRPv2 with Preempt & Object Tracking",
            commandSnippet = """
                track 1 interface Gi0/0 line-protocol
                interface Vlan10
                 standby version 2
                 standby 10 ip 10.10.10.1
                 standby 10 priority 110
                 standby 10 preempt delay minimum 30
                 standby 10 track 1 decrement 20
            """.trimIndent(),
            verifyCommand = "show standby brief",
            examTip = "HSRPv2 uses virtual MAC 0000.0C9F.Fxxx and multicast 224.0.0.102 (IPv4) allowing group numbers 0-4095.",
            pdfPageIndex = 208,
            isFreePreview = false
        ),
        CliCommandEntry(
            id = "cli_l2_sec",
            bookId = BookId.SWITCHING,
            topic = "L2 Security",
            title = "DHCP Snooping + Dynamic ARP Inspection",
            commandSnippet = """
                ip dhcp snooping
                ip dhcp snooping vlan 10,20
                ip arp inspection vlan 10,20
                interface Gi0/24
                 ip dhcp snooping trust
                 ip arp inspection trust
            """.trimIndent(),
            verifyCommand = "show ip dhcp snooping binding",
            examTip = "Mark uplink trunk ports toward the DHCP server as trusted; untrusted edge ports drop DHCP Offers and spoofed ARPs.",
            pdfPageIndex = 226,
            isFreePreview = false
        )
    )
}
