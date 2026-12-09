"""g/kWh = share * EF(g/GJ) * 0.0036 / efficiency, summed over coal, lignite, gas."""
import csv, os
os.chdir(os.path.dirname(os.path.abspath(__file__)))
# g/GJ: co2, so2, nox, pm25. Air pollutants: EMEP/EEA 2019 Tier 1. Gas CO2 56100: IPCC default (verify).
EF={'hard':(98300,820,209,3.4),'lignite':(101000,1680,247,3.2),'gas':(56100,0.281,89,0.89)}
EFF={'hard':0.36,'lignite':0.36,'gas':0.50}   # ASSUMPTION
# generation shares: hard coal, lignite, gas, year, source
MIX={'us-east-1':(.105,0,.390,2023,'EPA eGRID2023 rev1 SRVC'),
 'ap-south-1':(.75,0,.025,2023,'Ember GER 2024 coal; gas share ASSUMED'),
 'ap-southeast-1':(0,0,.94,2024,'EMA'),
 'ap-northeast-1':(.32,0,.33,2023,'Ember GER 2024'),
 'eu-central-1':(.075,.169,.150,2023,'Destatis/AGEB')}
long=[['region','pollutant','g_per_kwh','mix_year','data_class','mix_source']]
wide={}
for r,(h,l,g,y,s) in MIX.items():
    v=[sum(sh*EF[k][i]*0.0036/EFF[k] for k,sh in (('hard',h),('lignite',l),('gas',g))) for i in range(4)]
    wide[r]=v
    for p,x in zip(['co2','so2','nox','pm25'],v): long.append([r,p,f'{x:.5f}',y,'MODELED',s])
csv.writer(open('environmental_factors.csv','w',newline='')).writerows(long)
f0=open('env_factors.csv','w',newline=''); w=csv.writer(f0)
w.writerow(['region','slot','co2','so2','nox','pm25','data_class'])
for r,v in wide.items():
    for t in range(24): w.writerow([r,t]+[f'{x:.5f}' for x in v]+['MODELED'])
ref={'us-east-1':267.7,'ap-southeast-1':404,'eu-central-1':386}
q=[['region','modeled_co2','reference_co2','difference_pct']]
for r,x in ref.items(): q.append([r,f'{wide[r][0]:.1f}',x,f'{(wide[r][0]/x-1)*100:.1f}'])
csv.writer(open('data_quality_report.csv','w',newline='')).writerows(q)
csv.writer(open('missing_data_report.csv','w',newline='')).writerows([['item','status'],
 ['oil, biomass, waste, imports','Excluded from model'],['hourly variation','Not available; factors constant'],
 ['country-specific pollution controls','Not modeled'],['plant efficiencies','Assumed'],['India gas share','Assumed']])
csv.writer(open('environmental_sources.csv','w',newline='')).writerows([['item','url'],
 ['EMEP/EEA Tier 1 factors (via CCAC-SEI guide)','https://www.ccacoalition.org/sites/default/files/resources/files/CH3.1_CCAC-SEI%20Guide%20for%20Emission%20Assessment_2.pdf'],
 ['US mix and CO2 reference','https://19january2025snapshot.epa.gov/system/files/documents/2025-01/egrid2023_summary_tables_rev1.pdf'],
 ['India and Japan mix','https://ember-energy.org/latest-insights/global-electricity-review-2024/major-countries-and-regions/'],
 ['Germany mix','https://www.destatis.de/EN/Themes/Economic-Sectors-Enterprises/Energy/Production/Tables/gross-electricity-production.html'],
 ['Germany CO2 reference','https://openumwelt.de/server/api/core/bitstreams/e17f67b6-2013-49f4-92ec-697cde15cc40/content'],
 ['Singapore mix','https://www.ema.gov.sg/singapore-energy-statistics/Ch02/index2%5Cpar%5Cpar'],
 ['Singapore CO2 reference (secondary)','https://greencalculus.com/factors/grid-electricity-carbon-intensity-factors/']])
with open('data_quality_report.csv','a',newline='') as f:
    c=csv.writer(f); c.writerow([]); c.writerow(['us-east-1 pollutant','modeled','EPA_eGRID','ratio'])
    for p,i,e in (('so2',1,0.0685),('nox',2,0.1361)): c.writerow([p,f'{wide["us-east-1"][i]:.3f}',e,f'{wide["us-east-1"][i]/e:.1f}'])

f0.close()
# --- Region-specific overrides replace generic values where a source was found ---
OVR={('us-east-1','so2'):(0.0685,'SOURCED','EPA eGRID2023 rev1 SRVC'),
 ('us-east-1','nox'):(0.1361,'SOURCED','EPA eGRID2023 rev1 SRVC (rounded)'),
 ('ap-south-1','so2'):(0.75*8.04,'MODELED','Mittal et al. coal 8.04 g/kWh (2009-10) x coal share'),
 ('ap-south-1','nox'):(0.75*2.23,'MODELED','Coal 2.23 g/kWh cited value x coal share'),
 ('ap-south-1','pm25'):(0.75*8.04*229/5437,'MODELED','SO2 factor x TERI 2016 PM2.5/SO2 ratio x coal share'),
 ('ap-northeast-1','so2'):(0.65*0.2,'MODELED','KEPCO report: Japan thermal SOx 0.2 x thermal share'),
 ('ap-northeast-1','nox'):(0.65*0.2,'MODELED','KEPCO report: Japan thermal NOx 0.2 x thermal share')}
P=['co2','so2','nox','pm25']
for row in long[1:]:
    o=OVR.get((row[0],row[1]))
    if o:
        row[2],row[4],row[5]=f'{o[0]:.5f}',o[1],o[2]; wide[row[0]][P.index(row[1])]=o[0]
    else: row[5]+=' (generic fuel factors)'
with open('environmental_factors.csv','w',newline='') as f: csv.writer(f).writerows(long)
with open('env_factors.csv','w',newline='') as f:
    c=csv.writer(f); c.writerow(['region','slot','co2','so2','nox','pm25','data_class'])
    for r,v in wide.items():
        for t in range(24): c.writerow([r,t]+[f'{x:.5f}' for x in v]+['MODELED'])
with open('environmental_sources.csv','a',newline='') as f:
    csv.writer(f).writerows([['India SO2','https://gaftp.epa.gov/AIR/nei/ei_conference/EI20/session5/mmittal.pdf'],
    ['India NOx (secondary citation)','https://www.researchgate.net/publication/252068275_Estimation_of_Green_House_Gas_Emission_from_Indian_Coal_Based_Thermal_Power_Plant'],
    ['India PM2.5/SO2 ratio','https://www.teriin.org/sites/default/files/files/ap-Chapter4.pdf'],
    ['Japan SOx NOx','https://www.kepco.co.jp/english/corporate/list/report/pdf/promotion.pdf']])
