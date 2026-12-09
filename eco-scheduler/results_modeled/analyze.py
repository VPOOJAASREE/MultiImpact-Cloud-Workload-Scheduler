"""Figures, summary table and Holm-corrected p-values from the experiment CSVs. Run from project root."""
import pandas as pd, matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
d='results_modeled/'
s=pd.read_csv(d+'summary.csv'); p=pd.read_csv(d+'paired_tests.csv')
m=['co2_g','so2_g','nox_g','pm25_g']; st=['Conventional','CarbonOnly','MultiImpact']
b=s[(s.scenario=='baseline')&s.metric.isin(m)&s.strategy.isin(st)]
b[['strategy','metric','mean','ci95_half_width']].to_csv(d+'table_baseline.csv',index=False)
fig,ax=plt.subplots(1,4,figsize=(12,3.2))
for a,k in zip(ax,m):
    x=b[b.metric==k].set_index('strategy').loc[st]
    a.bar(['Conv.','Carbon','Multi'],x['mean'],yerr=x.ci95_half_width,capsize=3,color=['#999','#4477aa','#228833']); a.set_title(k)
fig.suptitle('PRELIMINARY: unvalidated factors (mean, 95% CI)'); fig.tight_layout(); fig.savefig(d+'figures/baseline.png',dpi=300)
# Holm step-down correction over every test that has a p-value
q=p.dropna(subset=['p_value']).sort_values('p_value').copy(); n=len(q)
q['p_holm']=[min(1,v*(n-i)) for i,v in enumerate(q.p_value)]; q['p_holm']=q.p_holm.cummax()
q.to_csv(d+'paired_tests_holm.csv',index=False)
print('tests',n,'raw<0.05',(q.p_value<0.05).sum(),'holm<0.05',(q.p_holm<0.05).sum())
w=s[(s.scenario=='weight_sensitivity')&s.strategy.str.startswith('Multi')&s.metric.isin(['co2_g','so2_g'])]
fig,ax=plt.subplots(1,2,figsize=(8,3.2))
for a,k in zip(ax,['co2_g','so2_g']):
    x=w[w.metric==k]; a.errorbar([float(t.split('=')[1][:-1]) for t in x.strategy],x['mean'],yerr=x.ci95_half_width,marker='o'); a.set_title(k); a.set_xlabel('environmental weight share')
fig.suptitle('PRELIMINARY'); fig.tight_layout(); fig.savefig(d+'figures/weight_sensitivity.png',dpi=300)
