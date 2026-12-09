package org.utic.privatevault;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.WindowManager;
import android.widget.*;
import java.math.BigDecimal;
import java.util.Locale;

public class UireActivity extends Activity {
    private LinearLayout body;
    private EditText amount,origin,developer;
    private TextView result;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);
        ScrollView scroll=new ScrollView(this);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        int p=(int)(20*getResources().getDisplayMetrics().density);body.setPadding(p,p,p,p);
        body.setBackgroundColor(Color.rgb(18,19,22));scroll.addView(body);setContentView(scroll);
        heading("UTIC · UIRE / UCE–360");
        label("PILOT / OFFLINE ONLY. No funds held, transferred or promised. No financial accounts or personal records collected.");
        heading("Creator livelihood");
        label("Funded research stipends, evaluation fees, grants, development milestones, licences, royalties, consulting, collaboration, bounties, patronage and explicit rights assignments. Awards require verified funding and signed agreements.");
        label("Proposed six-month pilot: 12 creators × PKR 50,000/month = PKR 3,600,000; prototype grants 600,000; engineering/security 600,000; independent evaluation/legal 360,000; administration/contingency 240,000. Total PKR 5,400,000. Committed: PKR 0 verified.");
        heading("360-unit distribution preview");
        amount=field("Distributable PKR","360000");
        origin=field("Originator units","180");
        developer=field("Developer units","108");
        result=label("");
        Button calculate=new Button(this);calculate.setText("Calculate preview");calculate.setAllCaps(false);body.addView(calculate);calculate.setOnClickListener(v->compute());compute();
        heading("Crypto-first settlement · NOT ENABLED");
        label("Native coins, stablecoins, tokens and layer-2 networks are candidates for review. Alternatives: Raast, bank transfer, cards, mobile wallets, gateways, remittance, CBDCs and tokenized deposits where available. No wallet connection or payment initiation in this build.");
        heading("UCE–360 · evidence register");
        label("12 dimensions × 6 indicators × 5 units. Utility, concept/logic, security, safety, reliability, adoption, integrity, liquidity, stability, legality, interoperability, governance/sustainability. Missing evidence remains unassessed; no numerical ratings are certified.");
        asset("BTC / Bitcoin mainnet","Native transfers; confirmations and double-spend risk. Assess volatility, fees and provider access.","https://developer.bitcoin.org/devguide/payment_processing.html");
        asset("ETH / Ethereum mainnet","Programmable transfer; proof-of-stake finality and dynamic gas. Review contract, custody and validator risk.","https://ethereum.org/developers/docs/consensus-mechanisms/pos/");
        asset("SOL / Solana mainnet","Transfer and programmable applications; commitment/finality levels. Require uptime and concentration evidence.","https://solana.com/developers/docs/core/transactions/confirmation");
        asset("XRP / XRP Ledger mainnet","Ledger settlement; validated-ledger consensus. Review destination tags, validator trust and custody.","https://xrpl.org/docs/concepts/consensus-protocol/consensus-structure");
        asset("USDC / network not yet selected","Issuer-reported reserves; conditional redemption and blocklisting. Verify exact contract, reserve reports and jurisdiction.","https://www.circle.com/transparency ; https://www.circle.com/legal/usdc-terms");
        label("USDT, ADA, LTC, DOGE, XMR and all other assets: intake eligible; evidence, exact network and compliance unassessed. No asset approved. First-party documentation is not an independent audit.");
        heading("Activation gates");
        label("Provider licence independently verified; legal scope confirmed; exact asset/network identity; security & audit clearance; AML/KYC/sanctions and tax; quote, expiry, fees, beneficiary and finality; explicit consent; independent receipt reconciliation. PVARA and SBP guidance required. No payment API keys or seed phrases belong in UTIC.");
        label("Funding status: NOT FUNDED. Independent panel, sponsor agreements, segregated funds and verified first tranche required before awards.");
        Button back=new Button(this);back.setText("Return to private vault");body.addView(back);back.setOnClickListener(v->finish());
    }
    private TextView label(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(15);t.setPadding(0,8,0,8);body.addView(t);return t;}
    private void heading(String s){TextView t=label(s);t.setTextColor(0xffe1c17e);t.setTextSize(21);}
    private EditText field(String name,String initial){label(name);EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);e.setTextColor(Color.WHITE);e.setText(initial);body.addView(e);return e;}
    private void asset(String n,String s,String url){heading(n);label("UNASSESSED / HOLD — "+s+"\nReference: "+url);}
    private void compute(){try{
        long minor=new BigDecimal(amount.getText().toString().trim()).movePointRight(2).longValueExact();
        int a=Integer.parseInt(origin.getText().toString().trim()),b=Integer.parseInt(developer.getText().toString().trim());
        if(a<0||a>360||b<0||b>360||a+b>360)throw new IllegalArgumentException();
        long[] parts=UireEngine.allocate(minor,new int[]{a,b,360-a-b});
        result.setText("Illustrative shares: originator "+money(parts[0])+"; developer "+money(parts[1])+"; research/others "+money(parts[2])+".\nNo payment or award created.");
    }catch(Exception e){result.setText("Enter a nonnegative PKR amount with at most two decimal places and integer shares totaling at most 360.");}}
    private static String money(long x){return "PKR "+BigDecimal.valueOf(x,2).toPlainString();}
}
