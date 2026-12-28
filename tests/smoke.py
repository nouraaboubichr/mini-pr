from playwright.sync_api import sync_playwright
import urllib.request,time,os
base=os.environ.get('APP_URL','http://127.0.0.1:8096')
op=urllib.request.build_opener(urllib.request.ProxyHandler({}))
for i in range(40):
 try:
  r=op.open(base,timeout=3);print('GET /',r.status,flush=True);break
 except Exception as e:
  if i==39: raise
  time.sleep(1)
with sync_playwright() as p:
 b=p.chromium.launch(args=['--no-sandbox','--disable-dev-shm-usage','--no-proxy-server'])
 page=b.new_page(viewport={'width':1440,'height':920},device_scale_factor=1,locale="fr-FR")
 page.set_default_timeout(7000)
 def go(path,expect):
  print('GET',path,flush=True)
  r=page.goto(base+path,wait_until='networkidle');assert r.status==200,(path,r.status,page.locator('body').inner_text());assert expect in page.locator('body').inner_text(),(path,expect,page.locator('body').inner_text())
 def shot(name):
  pass  # captures non requises pour vérifier les fonctionnalités
 go('/','Tableau de bord')
 shot('Location_01_Tableau_de_bord.png')
 go('/voitures','Parc automobile')
 assert page.locator('tbody tr').count()==6
 shot('Location_02_Parc_automobile.png')
 go('/voitures?segment=SUV&dispo=false','Hyundai Tucson')
 assert page.locator('tbody tr').count()==1
 go('/locations','Locations')
 assert page.locator('tbody tr').count()==5
 shot('Location_03_Contrats.png')
 go('/locations?statut=EN_COURS','Imane Alaoui')
 assert page.locator('tbody tr').count()==2
 go('/clients','Clients')
 go('/clients/form','Ajouter un client')
 for k,v in [('nom','Client Test'),('cin','TESTCIN'),('telephone','0600000000')]:page.locator('[name='+k+']').fill(v)
 page.get_by_role('button',name='Enregistrer').click();page.wait_for_url('**/clients',timeout=3000);assert 'Client Test' in page.locator('body').inner_text()
 page.locator('tr').filter(has_text='Client Test').get_by_role('link',name='Modifier').click()
 page.locator('[name=telephone]').fill('0611111111');page.get_by_role('button',name='Enregistrer').click();page.wait_for_url('**/clients');assert '0611111111' in page.locator('tr').filter(has_text='Client Test').inner_text()
 go('/voitures/form','Ajouter un véhicule')
 for k,v in [('immatriculation','TEST-123'),('marque','Test'),('modele','Demo'),('prixJour','250')]:page.locator('[name='+k+']').fill(v)
 page.locator('[name=segment]').select_option('SUV');page.get_by_role('button',name='Enregistrer').click();page.wait_for_url('**/voitures');assert 'TEST-123' in page.locator('body').inner_text()
 page.locator('tr').filter(has_text='TEST-123').get_by_role('link',name='Modifier').click()
 page.locator('[name=segment]').select_option('Compacte');page.get_by_role('button',name='Enregistrer').click();page.wait_for_url('**/voitures');assert 'Compacte' in page.locator('tr').filter(has_text='TEST-123').inner_text()
 go('/locations/form','Nouvelle location')
 v=page.locator('select[name=voitureId] option').filter(has_text='Test Demo').get_attribute('value')
 c=page.locator('select[name=clientId] option').filter(has_text='Client Test').get_attribute('value')
 page.locator('select[name=voitureId]').select_option(v);page.locator('select[name=clientId]').select_option(c);page.locator('input[name=dateDebut]').fill('2027-01-01');page.locator('input[name=dateFin]').fill('2027-01-04')
 assert '750' in page.locator('#total').inner_text()
 page.get_by_role('button',name='Enregistrer le contrat').click()
 page.wait_for_url('**/locations')
 row=page.locator('tr').filter(has_text='Client Test');assert '750' in row.inner_text() and 'En cours' in row.inner_text()
 go('/voitures','Test Demo');assert 'Indisponible' in page.locator('tr').filter(has_text='TEST-123').inner_text()
 # Reject new active contract on same unavailable car
 go('/locations/form','Nouvelle location')
 page.locator('select[name=voitureId]').select_option(v);page.locator('select[name=clientId]').select_option(c);page.get_by_role('button',name='Enregistrer le contrat').click();page.wait_for_url('**/locations/form');assert 'déjà indisponible' in page.locator('body').inner_text()
 go('/locations','Client Test');row=page.locator('tr').filter(has_text='Client Test')
 row.get_by_role('button',name='Retour').click();page.wait_for_url('**/locations');assert 'Terminée' in page.locator('tr').filter(has_text='Client Test').inner_text()
 go('/voitures','Test Demo');assert 'Disponible' in page.locator('tr').filter(has_text='TEST-123').inner_text()
 go('/locations','Client Test');page.once('dialog',lambda d:d.accept());page.locator('tr').filter(has_text='Client Test').get_by_role('button',name='Supprimer').click();page.wait_for_url('**/locations')
 assert 'Client Test' not in page.locator('body').inner_text()
 go('/voitures','Test Demo');page.once('dialog',lambda d:d.accept());page.locator('tr').filter(has_text='TEST-123').get_by_role('button',name='Supprimer').click();page.wait_for_url('**/voitures');assert 'TEST-123' not in page.locator('body').inner_text()
 go('/clients','Client Test');page.once('dialog',lambda d:d.accept());page.locator('tr').filter(has_text='Client Test').get_by_role('button',name='Supprimer').click();page.wait_for_url('**/clients');assert 'Client Test' not in page.locator('body').inner_text()
 print('Tests fonctionnels OK : pages, filtres, création/modification des clients et voitures, contrat, montant, refus de double location, retour, suppressions.',flush=True)
 b.close()
