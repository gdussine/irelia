package irelia.data.community;

public enum QueueTypes {


	QUEUE_ARAM_MAYHEM_TOURNAMENT_2410(2410,"ARAM: Mayhem Tournament"),
	QUEUE__1601(1601,""),
	QUEUE_CUSTOM_0(0,"Custom"),
	QUEUE__1603(1603,""),
	QUEUE__1602(1602,""),
	QUEUE__1605(1605,""),
	QUEUE__1604(1604,""),
	QUEUE_INTRO_830(830,"Intro"),
	QUEUE__1607(1607,""),
	QUEUE_BRAWL_3V3_2303(2303,"Brawl 3v3"),
	QUEUE__1606(1606,""),
	QUEUE_2V2_CLASSIC_SYDNEY_4307(4307,"2v2 Jade Sydney"),
	QUEUE__1609(1609,""),
	QUEUE_CLASSIC_CUSTOM_BLIND_PICK_3260(3260,"Classic Rift"),
	QUEUE_3V3_CLASSIC_4303(4303,"3v3 Jade"),
	QUEUE__1608(1608,""),
	QUEUE_INTRO_870(870,"Intro"),
	QUEUE_ARAM_MAYHEM_2401(2401,"ARAM: Mayhem"),
	QUEUE_ARAM_MAYHEM_CLASSIC_ISH_2450(2450,"ARAM: Mayhem Classic-ish"),
	QUEUE_CLASSIC_4320(4320,"Jade"),
	QUEUE_ARAM_MAYHEM_2400(2400,"ARAM: Mayhem"),
	QUEUE_CLASSIC_4321(4321,"Jade"),
	QUEUE_ARAM_MAYHEM_2403(2403,"ARAM: Mayhem"),
	QUEUE_ARAM_MAYHEM_2405(2405,"ARAM: Mayhem"),
	QUEUE_SWIFTPLAY_480(480,"Swiftplay"),
	QUEUE_1V0_RANKED_1101(1101,"1v0 (Ranked)"),
	QUEUE_BRAWL_2V2_2302(2302,"Brawl 2v2"),
	QUEUE_1V1_CLASSIC_SYDNEY_4306(4306,"1v1 Jade Sydney"),
	QUEUE_QUICKPLAY_490(490,"Quickplay"),
	QUEUE_RANKED_5S_710(710,"Ranked 5s"),
	QUEUE_2V2_CLASSIC_4302(4302,"2v2 Jade"),
	QUEUE_RANKED_FLEX_440(440,"Ranked Flex"),
	QUEUE_BOTS_EASY_1V1_893(893,"Bots Easy 1v1"),
	QUEUE_1V1_CLASSIC_4301(4301,"1v1 Jade"),
	QUEUE_2V0_RANKED_1102(1102,"2v0 (Ranked)"),
	QUEUE_CLASSIC_4310(4310,""),
	QUEUE_BRAWL_1V1_2301(2301,"Brawl 1v1"),
	QUEUE_NORMAL_400(400,"Normal"),
	QUEUE_INTERMEDIATE_890(890,"Intermediate"),
	QUEUE_INTERMEDIATE_850(850,"Intermediate"),
	QUEUE_CLASSIC_CUSTOM_DRAFT_PICK_3262(3262,"Classic Rift"),
	QUEUE_CLASSIC_4300(4300,"5v5 Jade"),
	QUEUE_ARAM_450(450,"ARAM"),
	QUEUE_TEAMFIGHT_TACTICS_RANKED_1100(1100,"Teamfight Tactics (Ranked)"),
	QUEUE_ARAM_MAYHEM_CLASSIC_ISH_3280(3280,"ARAM: Mayhem Classic-ish"),
	QUEUE_5V5_CLASSIC_SYDNEY_4305(4305,"5v5 Jade Sydney"),
	QUEUE_JADE_TENCENT_3261(3261,"Jade Tencent"),
	QUEUE__1612(1612,""),
	QUEUE__1611(1611,""),
	QUEUE__1614(1614,""),
	QUEUE__1613(1613,""),
	QUEUE_NORMAL_430(430,"Normal"),
	QUEUE__1616(1616,""),
	QUEUE__1615(1615,""),
	QUEUE__1618(1618,""),
	QUEUE__1617(1617,""),
	QUEUE_TEAMFIGHT_TACTICS_NORMAL_1090(1090,"Teamfight Tactics (Normal)"),
	QUEUE_BEGINNER_880(880,"Beginner"),
	QUEUE_TEAMFIGHT_TACTICS_HYPER_ROLL_1130(1130,"Teamfight Tactics (Hyper Roll)"),
	QUEUE_BRAWL_4V4_2304(2304,"Brawl 4v4"),
	QUEUE_4V4_CLASSIC_SYDNEY_4309(4309,"4v4 Jade Sydney"),
	QUEUE_BEGINNER_840(840,"Beginner"),
	QUEUE_BRAWL_1V0_2305(2305,"Brawl 1v0"),
	QUEUE_BRAWL_2300(2300,"Brawl"),
	QUEUE_4V4_CLASSIC_4304(4304,"4v4 Jade"),
	QUEUE_3V3_CLASSIC_SYDNEY_4308(4308,"3v3 Jade Sydney"),
	QUEUE_RANKED_SOLODUO_420(420,"Ranked Solo/Duo");

    private long id;
    private String name;

    private QueueTypes(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

	public static QueueTypes from(long id){
		for(QueueTypes value : values())
			if(value.getId() == id) return value;
		return values()[0];
	}
}

