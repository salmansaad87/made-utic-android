# UIRE–360 / UCE–360 pilot implementation and funding proposal
9 December 2026 • Private working proposal • Saad Salman, project initiator
Status: no independent certification, provider contract, regulatory authorization or committed funding. No live payments.

## Scope and creator protection
UTIC documents eligible original contributions and negotiates compensation by contract, not by automatic ownership of ideas. Every grant, evaluation, development milestone, license, royalty, consultancy, collaboration, bounty, patronage or assignment has a separately signed agreement and verified source of funds. Do not require creators to buy a token, surrender rights, pay an application fee, disclose genetics or invest to receive awards. Alternative identity methods required at program level. No guarantee of income. Existing UOAP 3.6% post-sale service fee is separate; no global UIRE fee assumed.

## Funding request: PKR 5,400,000
Illustrative six-month cohort; 12 creators; PKR 50,000 each per month (gross, subject to applicable tax). Not a wage adequacy or legal minimum-wage finding.
- Stipends: 12 × 6 × 50,000 = 3,600,000
- Prototype grants: 600,000
- Engineering/security: 600,000
- Independent evaluation and legal: 360,000
- Administration/contingency: 240,000
- Total: 5,400,000. Verified committed funding: 0. Gap: 5,400,000.
No award until signed funding agreements and segregated cash coverage for the promised award duration are independently confirmed. No unsecured advances. Stipends payable in PKR or other lawfully agreed currency; voluntary eligible crypto settlement only with transparent locked quote and fiat fallback. Do not fund stipends from speculative asset appreciation, token issuance or participant deposits. Sponsor may fund direct to eligible program operator or regulated disbursement partner; no commingling with founder money.

## Pilot governance
Month 1: legal/operator eligibility, external security review, participant consent, provider due diligence and funding verification; no enrollment obligation before funds.
Months 2–5: 12 participants across idea, logic, design, code and practical research; monthly evidence and stipend reconciliation; independently approved prototype grants.
Month 6: outcomes, audited reconciliation, recipient feedback, appeal outcomes and next-stage plan.
Selection: documented contribution and need, feasibility, potential benefit, ethical/safety plan; do not require successful patent or proven hypothesis. Independent panel of at least three reviewers; declare conflicts, recuse, offer appeal; anonymize applications where feasible. Award criteria and scores published with consent and no secret IP. Founder cannot approve own award. Grievance mechanism and budget reporting. Deliverables: 12 dated contributor dossiers, up to 12 prototypes/research dossiers, payment reconciliation, safety review; no guaranteed inventions or commercial returns. Participant may decline publication. Use a signed sponsor agreement specifying eligible costs, ownership, disbursement, reporting, disputes and unused funds.

## Independent UCE protocol
12 dimensions × 6 indicators × 5 units = 360. Score 0–5 against evidence; unknown stays unknown, no total while any of 72 is unknown. A score is not an investment recommendation or legal permission. Reviewers independent of issuers and sponsors, disclose holdings/conflicts and date/source each indicator; second independent reviewer, dispute/retest process. Do not approve any asset with unresolved critical security, custody, legal, fraud or settlement issues. Require 90-day review and event-triggered reassessment; record version, jurisdiction, native chain or exact token contract and bridge status. All assets may be proposed; none auto-approved.

## Evidence screening snapshot (not independently audited)
BTC / native Bitcoin: peer-to-peer payments, probabilistic settlement; require confirmation policy, volatility, fee, custody and access data. https://developer.bitcoin.org/devguide/payment_processing.html
ETH / native Ethereum: PoS checkpoint finality; review dynamic gas, contract exposure, concentration and reliability. https://ethereum.org/developers/docs/consensus-mechanisms/pos/ ; https://ethereum.org/developers/docs/consensus-mechanisms/pos/faqs/
SOL / native Solana: commitment levels; require independent uptime, incident and validator data. https://solana.com/developers/docs/core/transactions/confirmation
XRP / native XRPL: validated-ledger consensus; review trust configuration, destination tags, custody and liquidity. https://xrpl.org/docs/concepts/consensus-protocol/consensus-structure
USDC / chain-specific token not selected: issuer reserve reporting and conditional redemption; freezing risk; verify latest independent assurance and exact token identity. https://www.circle.com/transparency ; https://www.circle.com/legal/usdc-terms
USDT, ADA, LTC, DOGE, XMR and remaining assets: candidate intake only, unassessed. No numerical rating issued and no approval, including for the five screened assets. Source documentation is primary protocol/issuer evidence, not independent audit. Outstanding evidence includes independent incident history, adoption, liquidity, reserve assurance where relevant, user outcomes, decentralization, environmental data, jurisdiction and current provider license.

## Regulatory submission brief (unsigned; not submitted)
Request PVARA classification and written guidance for non-custodial creator compensation workflow, including whether routing to licensed VASPs requires authorization, appropriate sandbox/NOC/licensing process, eligible cross-border routes, reporting and AML/CFT requirements. No token issuance, custody, exchange, matching or transfer service in offline build. Where applicable obtain authorization BEFORE live offering, marketing or onboarding. No reliance on NOC as full license. Verify scope and authenticity with PVARA.
Sources: https://www.pvara.gov.pk/licensing ; https://www.pvara.gov.pk/regulations ; https://www.pvara.gov.pk/advisories/virtual-asset-announcements-and-activities
For conventional routes, engage an SBP-regulated bank/EMI/PSP for Raast P2M and authorized card/wallet/bank payout. https://www.sbp.org.pk/our-subsidiaries/raast/join-raast ; https://archive.sbp.org.pk/bprd/2026/CL10.htm
Required provider evidence: legal entity and licence number/scope, supported asset/chain, geographic and consumer eligibility, KYC/AML/sanctions, custody segregation, withdrawal and recovery controls, fees, FX quote expiry, security audits and incident disclosure, sandbox credentials, webhook signature/replay protection, independent settlement reconciliation, returns and complaints, tax records. No real-money pilot before compliance, security and owner approvals. All routes disabled. No seed phrases or private keys stored.

## Proposed sponsor inquiry (not submitted)
Subject: UIRE–360 — six-month intellectual creator livelihood pilot
We seek a qualified institutional partner and PKR 5.4 million in documented grant or sponsorship commitments for a 12-person, six-month pilot rewarding original intellectual work, with PKR 3.6 million reserved for stipends. UTIC's provenance and licensing process will record contributions; payment integration remains offline until approved. We request eligibility guidance, next funding call information and independent governance support. No financial return is promised. No confidential technical documents are attached.

## Candidate funding routes (not commitments)
- Ignite SPARK/ELEVATE: https://ignite.org.pk/spark-elevate/ ; https://segms.ignite.org.pk/ ; https://segms.ignite.org.pk/rules. Portal shows last submission date 2 Nov 2026 (past); registered Pakistani entity required. Contact for future call; creator stipend eligibility not assumed.
- Ignite Pakistan Startup Fund: https://ignite.org.pk/pakistan-startup-fund/ . Up to 30% of qualifying investment round; not a standalone stipend grant. Needs eligible entity, qualifying investment and approval.
- University research partner or philanthropic/corporate sponsor: seek funding of signed cohort budget; no confirmed counterparties.
No submission or external sharing authorized by this document.

## App implementation & release gate
UireActivity reachable from MainActivity, locks private vault first; non-exported activity, no network permission, no biometric or personal data, no payment SDK or keys. Calculator only: integer minor units with deterministic rounding. UCE screening read-only; full 72-indicator workflow and independent review remain outside current UI. UireEngine score function rejects invalid scores and returns null for unknowns. This branch is a prototype, not a live earning program. Existing biometric vault and app identity untouched. Run Java self-test, assembleDebug, test on Android 12 with dummy data, check vault import/unlock/sign/lock regressions, screen lifecycle and signed release continuity. Independent review before merge or release. No change to installed app until rebuilt and installed.
