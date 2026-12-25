
- D1: we save the server time got from api response. and calculate it with device up time since last restart. 
- D2: status  = awaiting payment -> pending sync -> syncing -> synced or sync failed
- D3: order client id created when first time pressed card/cash pay. card/payment ref created before calling charge and later status updated
- D4: card first then cash. take cash only if card decline or couldn't cover payment
- D5: it will send and print the price which was calculated and saved after payment